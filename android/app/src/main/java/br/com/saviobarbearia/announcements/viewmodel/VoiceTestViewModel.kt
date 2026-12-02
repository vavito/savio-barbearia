package br.com.saviobarbearia.announcements.viewmodel

import android.app.Application
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import br.com.saviobarbearia.BuildConfig
import br.com.saviobarbearia.announcements.domain.ANNOUNCEMENT_TTL_MILLIS
import br.com.saviobarbearia.announcements.domain.AnnouncementEvent
import br.com.saviobarbearia.announcements.domain.AnnouncementStatus
import br.com.saviobarbearia.announcements.domain.NewAnnouncement
import br.com.saviobarbearia.announcements.service.AnnouncementPlaybackService
import br.com.saviobarbearia.app.BarbeariaApplication
import java.util.Locale
import java.util.UUID
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

enum class VoiceAvailability {
    INITIALIZING,
    READY_PT_BR,
    LANGUAGE_ONLY,
    MISSING_DATA,
    NOT_SUPPORTED,
    ENGINE_ERROR,
}

enum class SpeechPlaybackStatus {
    IDLE,
    QUEUED,
    SCHEDULED,
    SPEAKING,
    COMPLETED,
    INTERRUPTED,
    FOCUS_DENIED,
    FOCUS_LOST,
    ERROR,
}

data class VoiceTestUiState(
    val availability: VoiceAvailability = VoiceAvailability.INITIALIZING,
    val speechPlaybackStatus: SpeechPlaybackStatus = SpeechPlaybackStatus.IDLE,
    val speechErrorCode: Int? = null,
    val recentEvents: List<AnnouncementEvent> = emptyList(),
    val pendingCount: Int = 0,
    val queueMessage: String? = null,
    val hasLastDebugBatch: Boolean = false,
)

class VoiceTestViewModel(application: Application) : AndroidViewModel(application) {
    var uiState by mutableStateOf(VoiceTestUiState())
        private set

    private val mainHandler = Handler(Looper.getMainLooper())
    private val repository = (application as BarbeariaApplication).announcementQueueRepository
    private var textToSpeech: TextToSpeech? = null
    private var isCleared = false
    private var receiverRegistered = false
    private var lastDebugBatch: List<NewAnnouncement> = emptyList()

    private val playbackStateReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action != AnnouncementPlaybackService.ACTION_PLAYBACK_STATE) return

            val statusName = intent.getStringExtra(AnnouncementPlaybackService.EXTRA_PLAYBACK_STATUS)
                ?: return
            val status = runCatching { SpeechPlaybackStatus.valueOf(statusName) }.getOrNull()
                ?: return
            val errorCode = if (intent.hasExtra(AnnouncementPlaybackService.EXTRA_ERROR_CODE)) {
                intent.getIntExtra(AnnouncementPlaybackService.EXTRA_ERROR_CODE, TextToSpeech.ERROR)
            } else {
                null
            }
            uiState = uiState.copy(speechPlaybackStatus = status, speechErrorCode = errorCode)
        }
    }

    init {
        registerPlaybackStateReceiver()
        observeQueue()
        initializeTextToSpeech()
    }

    fun speakSample(announcement: String) {
        enqueueAndProcess(listOf(newAnnouncement(announcement)))
    }

    fun scheduleSample(announcement: String) {
        if (!BuildConfig.DEBUG) return
        enqueueAndProcess(
            events = listOf(newAnnouncement(announcement, DEBUG_TEST_DELAY_MILLIS)),
            initialStatus = SpeechPlaybackStatus.SCHEDULED,
        )
    }

    fun enqueueDebugBatch() {
        if (!BuildConfig.DEBUG || uiState.availability != VoiceAvailability.READY_PT_BR) return
        val batchId = UUID.randomUUID().toString()
        lastDebugBatch = (1..DEBUG_BATCH_SIZE).map { index ->
            newAnnouncement(
                text = "Teste da fila, anúncio $index de $DEBUG_BATCH_SIZE. Verificação de sequência.",
                eventId = "debug-$batchId-$index",
            )
        }
        uiState = uiState.copy(hasLastDebugBatch = true, queueMessage = null)
        enqueueAndProcess(lastDebugBatch)
    }

    fun savePendingPersistenceProbe() {
        if (!BuildConfig.DEBUG) return
        val now = System.currentTimeMillis()
        val probe = NewAnnouncement(
            eventId = "debug-persistence-${UUID.randomUUID()}",
            text = "Teste de persistência. Não é um agendamento real.",
            createdAtMillis = now,
            availableAtMillis = now + 60_000L,
            expiresAtMillis = now - 1L,
        )
        viewModelScope.launch {
            val inserted = runCatching { repository.enqueue(listOf(probe)) }.getOrDefault(0)
            uiState = uiState.copy(
                queueMessage = if (inserted == 1) {
                    "Pendência de teste salva; ela não inicia áudio."
                } else {
                    "Não foi possível salvar a pendência de teste."
                },
            )
        }
    }

    fun resendLastDebugBatch() {
        if (!BuildConfig.DEBUG || lastDebugBatch.isEmpty()) return
        viewModelScope.launch {
            val inserted = runCatching { repository.enqueue(lastDebugBatch) }.getOrElse {
                uiState = uiState.copy(queueMessage = "Não foi possível salvar o lote: ${it.message}")
                return@launch
            }
            val duplicates = lastDebugBatch.size - inserted
            uiState = uiState.copy(
                queueMessage = "$inserted novo(s); $duplicates duplicado(s).",
            )
            if (inserted > 0) startQueueService()
        }
    }

    fun processPending() {
        if (uiState.pendingCount > 0) startQueueService()
    }

    fun retry(eventId: String) {
        viewModelScope.launch {
            val queued = runCatching { repository.retry(eventId) }.getOrDefault(false)
            if (queued) {
                uiState = uiState.copy(queueMessage = "Anúncio enviado novamente para a fila.")
                startQueueService()
            }
        }
    }

    fun stopSample() {
        val stopIntent = Intent(getApplication<Application>(), AnnouncementPlaybackService::class.java)
            .setAction(AnnouncementPlaybackService.ACTION_STOP)
        try {
            getApplication<Application>().startService(stopIntent)
        } catch (_: RuntimeException) {
            uiState = uiState.copy(queueMessage = "Não foi possível interromper a fila.")
        }
    }

    override fun onCleared() {
        isCleared = true
        if (receiverRegistered) {
            getApplication<Application>().unregisterReceiver(playbackStateReceiver)
            receiverRegistered = false
        }
        textToSpeech?.shutdown()
        textToSpeech = null
        super.onCleared()
    }

    private fun observeQueue() {
        viewModelScope.launch {
            repository.recentEvents.collect { events ->
                uiState = uiState.copy(recentEvents = events)
            }
        }
        viewModelScope.launch {
            repository.pendingCount.collect { count ->
                uiState = uiState.copy(pendingCount = count)
            }
        }
    }

    private fun newAnnouncement(
        text: String,
        delayMillis: Long = 0L,
        eventId: String = "debug-${UUID.randomUUID()}",
    ): NewAnnouncement {
        val now = System.currentTimeMillis()
        return NewAnnouncement(
            eventId = eventId,
            text = text,
            createdAtMillis = now,
            availableAtMillis = now + delayMillis,
            expiresAtMillis = now + ANNOUNCEMENT_TTL_MILLIS,
        )
    }

    private fun enqueueAndProcess(
        events: List<NewAnnouncement>,
        initialStatus: SpeechPlaybackStatus = SpeechPlaybackStatus.QUEUED,
    ) {
        if (uiState.availability != VoiceAvailability.READY_PT_BR) return
        viewModelScope.launch {
            val inserted = runCatching { repository.enqueue(events) }.getOrElse {
                uiState = uiState.copy(queueMessage = "Não foi possível salvar o anúncio: ${it.message}")
                return@launch
            }
            if (inserted == 0) {
                uiState = uiState.copy(queueMessage = "Nenhum anúncio novo foi adicionado.")
                return@launch
            }
            uiState = uiState.copy(
                speechPlaybackStatus = initialStatus,
                speechErrorCode = null,
                queueMessage = null,
            )
            startQueueService()
        }
    }

    private fun startQueueService() {
        val serviceIntent = Intent(getApplication<Application>(), AnnouncementPlaybackService::class.java)
            .setAction(AnnouncementPlaybackService.ACTION_PROCESS_QUEUE)
        try {
            getApplication<Application>().startForegroundService(serviceIntent)
        } catch (_: RuntimeException) {
            uiState = uiState.copy(
                speechPlaybackStatus = SpeechPlaybackStatus.ERROR,
                speechErrorCode = TextToSpeech.ERROR,
                queueMessage = "O serviço de reprodução não pôde iniciar. A fila continua salva.",
            )
        }
    }

    private fun initializeTextToSpeech() {
        uiState = uiState.copy(availability = VoiceAvailability.INITIALIZING)
        try {
            textToSpeech = TextToSpeech(getApplication<Application>().applicationContext) { status ->
                mainHandler.post {
                    if (!isCleared) handleInitialization(status)
                }
            }
        } catch (_: RuntimeException) {
            uiState = uiState.copy(availability = VoiceAvailability.ENGINE_ERROR)
        }
    }

    private fun handleInitialization(status: Int) {
        val engine = textToSpeech
        if (status != TextToSpeech.SUCCESS || engine == null) {
            uiState = uiState.copy(availability = VoiceAvailability.ENGINE_ERROR)
            return
        }

        val brazilianPortuguese = Locale.forLanguageTag("pt-BR")
        val availability = when (engine.isLanguageAvailable(brazilianPortuguese)) {
            TextToSpeech.LANG_MISSING_DATA -> VoiceAvailability.MISSING_DATA
            TextToSpeech.LANG_NOT_SUPPORTED -> VoiceAvailability.NOT_SUPPORTED
            else -> {
                val result = engine.setLanguage(brazilianPortuguese)
                when {
                    result >= TextToSpeech.LANG_COUNTRY_AVAILABLE -> VoiceAvailability.READY_PT_BR
                    result >= TextToSpeech.LANG_AVAILABLE -> VoiceAvailability.LANGUAGE_ONLY
                    result == TextToSpeech.LANG_MISSING_DATA -> VoiceAvailability.MISSING_DATA
                    else -> VoiceAvailability.NOT_SUPPORTED
                }
            }
        }
        uiState = uiState.copy(availability = availability)
    }

    @Suppress("DEPRECATION")
    private fun registerPlaybackStateReceiver() {
        val context = getApplication<Application>().applicationContext
        val filter = IntentFilter(AnnouncementPlaybackService.ACTION_PLAYBACK_STATE)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.registerReceiver(playbackStateReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            context.registerReceiver(playbackStateReceiver, filter)
        }
        receiverRegistered = true
    }

    private companion object {
        const val DEBUG_TEST_DELAY_MILLIS = 10_000L
        const val DEBUG_BATCH_SIZE = 20
    }
}
