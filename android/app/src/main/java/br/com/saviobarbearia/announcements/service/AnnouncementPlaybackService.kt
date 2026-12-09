package br.com.saviobarbearia.announcements.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.drawable.Icon
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Build
import android.os.IBinder
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import br.com.saviobarbearia.R
import br.com.saviobarbearia.BuildConfig
import br.com.saviobarbearia.announcements.domain.AnnouncementEvent
import br.com.saviobarbearia.announcements.domain.AnnouncementStatus
import br.com.saviobarbearia.announcements.repository.AnnouncementQueueRepository
import br.com.saviobarbearia.app.BarbeariaApplication
import br.com.saviobarbearia.app.MainActivity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale

class AnnouncementPlaybackService : Service() {
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val queueSignal = Channel<Unit>(capacity = Channel.CONFLATED)
    private lateinit var repository: AnnouncementQueueRepository
    private var queueLoopJob: Job? = null
    private var latestStartId = 0
    private var stopRequested = false

    private var textToSpeech: TextToSpeech? = null
    private var clipPlayer: MediaPlayer? = null
    private var ttsReady: CompletableDeferred<Boolean>? = null
    private var activeEventId: String? = null
    private var pendingSpeechResult: CompletableDeferred<SpeechResult>? = null

    private var audioManager: AudioManager? = null
    private var audioFocusRequest: AudioFocusRequest? = null
    private var hasAudioFocus = false
    private val speechAudioAttributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_MEDIA)
        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
        .build()
    private val audioFocusChangeListener = AudioManager.OnAudioFocusChangeListener { focusChange ->
        handleAudioFocusChange(focusChange)
    }

    override fun onCreate() {
        super.onCreate()
        repository = (application as BarbeariaApplication).announcementQueueRepository
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        latestStartId = startId
        when (intent?.action) {
            ACTION_PROCESS_QUEUE -> startQueueProcessing()
            ACTION_STOP -> stopQueueProcessing()
            else -> stopSelfResult(startId)
        }
        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        serviceScope.cancel()
        queueSignal.close()
        releaseClip()
        abandonAudioFocus()
        textToSpeech?.stop()
        textToSpeech?.shutdown()
        textToSpeech = null
        super.onDestroy()
    }

    private fun startQueueProcessing() {
        if (queueLoopJob?.isActive == true) {
            queueSignal.trySend(Unit)
            return
        }

        stopRequested = false
        try {
            promoteToForeground()
        } catch (error: RuntimeException) {
            Log.e(TAG, "Could not promote announcement service", error)
            stopSelfResult(latestStartId)
            return
        }

        queueLoopJob = serviceScope.launch {
            try {
                processQueue()
            } catch (cancelled: CancellationException) {
                if (!stopRequested) throw cancelled
            } catch (error: Exception) {
                Log.e(TAG, "Announcement queue processing failed", error)
            } finally {
                activeEventId = null
                pendingSpeechResult = null
                abandonAudioFocus()
                stopForeground(STOP_FOREGROUND_REMOVE)
                queueLoopJob = null
                stopSelfResult(latestStartId)
            }
        }
    }

    private suspend fun processQueue() {
        while (!stopRequested) {
            val event = repository.claimNextAvailable()
            if (event != null) {
                processEvent(event)
                continue
            }

            val nextAvailableAt = repository.nextAvailableAt()
            if (nextAvailableAt != null) {
                abandonAudioFocus()
                updateNotification(R.string.playback_notification_scheduled)
                val waitMillis = (nextAvailableAt - System.currentTimeMillis()).coerceAtLeast(0L)
                withTimeoutOrNull(waitMillis) { queueSignal.receive() }
                continue
            }

            // An enqueue can arrive while the database query is suspended.
            if (queueSignal.tryReceive().isSuccess) continue
            break
        }
    }

    private suspend fun processEvent(event: AnnouncementEvent) {
        activeEventId = event.eventId
        sendPlaybackState(event.eventId, PLAYBACK_QUEUED)
        updateNotification(R.string.playback_notification_queued)

        val result = speak(event)
        val persisted = runCatching {
            repository.finish(event.eventId, result.status, result.error)
        }.onFailure { error ->
            Log.e(TAG, "Could not persist announcement result", error)
        }.getOrDefault(false)

        if (!persisted) {
            sendPlaybackState(event.eventId, PLAYBACK_ERROR, TextToSpeech.ERROR)
            stopRequested = true
        } else {
            val logId = event.eventId.replace(Regex("[\\r\\n\\t]"), "_")
            Log.i("AnnouncementTrace", "playback_result eventId=$logId status=${result.status} attempt=${event.attemptCount}")
            sendPlaybackState(event.eventId, result.playbackStatus, result.errorCode)
        }

        activeEventId = null
        pendingSpeechResult = null
        if (result.status != AnnouncementStatus.COMPLETED) {
            stopRequested = true
        }
        if (result.status == AnnouncementStatus.COMPLETED && !stopRequested) {
            updateNotification(R.string.playback_notification_queued)
        }
    }

    private suspend fun speak(event: AnnouncementEvent): SpeechResult {
        if (BuildConfig.DEBUG && event.text == CEDAR_TEST_TEXT) {
            Log.i(TAG, "playback_source=cedar_clip eventId=${event.eventId}")
            return playCedarClip()
        }
        Log.i(TAG, "playback_source=android_tts eventId=${event.eventId}")
        if (!ensureSpeechEngine()) {
            return SpeechResult.failed(TextToSpeech.ERROR, "TTS engine unavailable")
        }
        if (stopRequested) return SpeechResult.interrupted("stopped by user")
        if (!requestTransientAudioFocus()) {
            return SpeechResult(
                status = AnnouncementStatus.FAILED,
                playbackStatus = PLAYBACK_FOCUS_DENIED,
                error = "audio focus denied",
                errorCode = null,
            )
        }
        if (stopRequested) {
            abandonAudioFocus()
            return SpeechResult.interrupted("stopped by user")
        }

        val result = CompletableDeferred<SpeechResult>()
        pendingSpeechResult = result
        val engine = textToSpeech
        val speakResult = engine?.speak(
            event.text,
            TextToSpeech.QUEUE_FLUSH,
            null,
            event.eventId,
        ) ?: TextToSpeech.ERROR

        if (speakResult != TextToSpeech.SUCCESS) {
            result.complete(SpeechResult.failed(speakResult, "TTS speak() failed"))
        }
        return result.await()
    }

    private suspend fun playCedarClip(): SpeechResult {
        if (stopRequested) return SpeechResult.interrupted("stopped by user")
        if (!requestTransientAudioFocus()) {
            return SpeechResult(AnnouncementStatus.FAILED, PLAYBACK_FOCUS_DENIED, "audio focus denied", null)
        }
        val result = CompletableDeferred<SpeechResult>()
        pendingSpeechResult = result
        try {
            val resource = resources.getIdentifier("cedar_preview", "raw", packageName)
            check(resource != 0) { "Cedar debug clip unavailable" }
            val player = checkNotNull(MediaPlayer.create(
                this, resource, speechAudioAttributes, AudioManager.AUDIO_SESSION_ID_GENERATE,
            ))
            clipPlayer = player
            player.setOnCompletionListener { result.complete(SpeechResult.completed()) }
            player.setOnErrorListener { _, _, _ ->
                result.complete(SpeechResult.failed(TextToSpeech.ERROR, "Cedar playback failed"))
                true
            }
            if (stopRequested || result.isCompleted) {
                return SpeechResult.interrupted("playback interrupted before start")
            }
            updateNotification(R.string.playback_notification_speaking)
            activeEventId?.let { sendPlaybackState(it, PLAYBACK_SPEAKING) }
            player.start()
            return result.await()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: RuntimeException) {
            return SpeechResult.failed(TextToSpeech.ERROR, "Cedar clip unavailable or playback failed")
        } finally {
            releaseClip()
        }
    }

    private fun releaseClip() {
        clipPlayer?.release()
        clipPlayer = null
    }

    private suspend fun ensureSpeechEngine(): Boolean {
        ttsReady?.let { return it.await() }

        val ready = CompletableDeferred<Boolean>()
        ttsReady = ready
        try {
            textToSpeech = TextToSpeech(applicationContext) { status ->
                serviceScope.launch {
                    ready.complete(configureSpeechEngine(status))
                }
            }
        } catch (error: RuntimeException) {
            Log.e(TAG, "Could not initialize TextToSpeech", error)
            ready.complete(false)
        }
        return ready.await()
    }

    private fun configureSpeechEngine(status: Int): Boolean {
        val engine = textToSpeech ?: return false
        if (status != TextToSpeech.SUCCESS) return false
        if (engine.setAudioAttributes(speechAudioAttributes) != TextToSpeech.SUCCESS) return false
        if (engine.setLanguage(Locale.forLanguageTag("pt-BR")) < TextToSpeech.LANG_AVAILABLE) return false

        engine.setOnUtteranceProgressListener(
            object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String) {
                    serviceScope.launch {
                        if (utteranceId == activeEventId) {
                            updateNotification(R.string.playback_notification_speaking)
                            sendPlaybackState(utteranceId, PLAYBACK_SPEAKING)
                        }
                    }
                }

                override fun onDone(utteranceId: String) {
                    completeSpeech(utteranceId, SpeechResult.completed())
                }

                @Suppress("DEPRECATION", "OVERRIDE_DEPRECATION")
                override fun onError(utteranceId: String) {
                    completeSpeech(utteranceId, SpeechResult.failed(TextToSpeech.ERROR, "TTS error"))
                }

                override fun onError(utteranceId: String, errorCode: Int) {
                    completeSpeech(
                        utteranceId,
                        SpeechResult.failed(errorCode, "TTS error code $errorCode"),
                    )
                }

                override fun onStop(utteranceId: String, interrupted: Boolean) {
                    val result = if (interrupted) {
                        SpeechResult.interrupted("TTS stopped before completion")
                    } else {
                        SpeechResult.completed()
                    }
                    completeSpeech(utteranceId, result)
                }
            },
        )
        return true
    }

    private fun completeSpeech(utteranceId: String, result: SpeechResult) {
        if (utteranceId != activeEventId) return
        serviceScope.launch { pendingSpeechResult?.complete(result) }
    }

    private fun stopQueueProcessing() {
        stopRequested = true
        if (activeEventId != null) {
            releaseClip()
            textToSpeech?.stop()
            pendingSpeechResult?.complete(SpeechResult.interrupted("stopped by user"))
        } else {
            queueLoopJob?.cancel()
            if (queueLoopJob == null) {
                abandonAudioFocus()
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelfResult(latestStartId)
            }
        }
    }

    private fun requestTransientAudioFocus(): Boolean {
        if (hasAudioFocus) return true

        val manager = getSystemService(AudioManager::class.java)
        val request = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
            .setAudioAttributes(speechAudioAttributes)
            .setOnAudioFocusChangeListener(audioFocusChangeListener)
            .setAcceptsDelayedFocusGain(false)
            .build()
        audioManager = manager
        audioFocusRequest = request

        val result = try {
            manager.requestAudioFocus(request)
        } catch (_: RuntimeException) {
            AudioManager.AUDIOFOCUS_REQUEST_FAILED
        }
        if (result == AudioManager.AUDIOFOCUS_REQUEST_GRANTED) {
            hasAudioFocus = true
            return true
        }

        abandonAudioFocus()
        return false
    }

    private fun handleAudioFocusChange(focusChange: Int) {
        if (focusChange == AudioManager.AUDIOFOCUS_GAIN || activeEventId == null) return

        if (focusChange == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK) {
            Log.i(TAG, "Audio focus ducked while playing $activeEventId")
            return
        }

        val eventId = activeEventId ?: return
        releaseClip()
        textToSpeech?.stop()
        pendingSpeechResult?.complete(
            SpeechResult.interrupted("audio focus lost", PLAYBACK_FOCUS_LOST),
        )
        Log.i(TAG, "Audio focus lost while playing $eventId")
    }

    private fun abandonAudioFocus() {
        val request = audioFocusRequest
        val manager = audioManager
        if (request != null && manager != null) manager.abandonAudioFocusRequest(request)
        audioFocusRequest = null
        audioManager = null
        hasAudioFocus = false
    }

    private fun promoteToForeground() {
        val notification = buildNotification(R.string.playback_notification_queued)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK,
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun updateNotification(messageResource: Int) {
        getSystemService(NotificationManager::class.java)
            .notify(NOTIFICATION_ID, buildNotification(messageResource))
    }

    private fun buildNotification(messageResource: Int): Notification {
        val openAppIntent = PendingIntent.getActivity(
            this,
            REQUEST_OPEN_APP,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val stopIntent = PendingIntent.getService(
            this,
            REQUEST_STOP_PLAYBACK,
            Intent(this, AnnouncementPlaybackService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        return Notification.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_voice)
            .setContentTitle(getString(R.string.app_name))
            .setContentText(getString(messageResource))
            .setContentIntent(openAppIntent)
            .setCategory(Notification.CATEGORY_SERVICE)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .addAction(
                Notification.Action.Builder(
                    Icon.createWithResource(this, android.R.drawable.ic_media_pause),
                    getString(R.string.playback_notification_stop),
                    stopIntent,
                ).build(),
            )
            .build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val channel = NotificationChannel(
            CHANNEL_ID,
            getString(R.string.playback_notification_channel_name),
            NotificationManager.IMPORTANCE_LOW,
        ).apply {
            description = getString(R.string.playback_notification_channel_description)
            setSound(null, null)
            enableVibration(false)
        }
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    private fun sendPlaybackState(eventId: String, status: String, errorCode: Int? = null) {
        val intent = Intent(ACTION_PLAYBACK_STATE)
            .setPackage(packageName)
            .putExtra(EXTRA_UTTERANCE_ID, eventId)
            .putExtra(EXTRA_PLAYBACK_STATUS, status)
        errorCode?.let { intent.putExtra(EXTRA_ERROR_CODE, it) }
        sendBroadcast(intent)
    }

    private data class SpeechResult(
        val status: AnnouncementStatus,
        val playbackStatus: String,
        val error: String?,
        val errorCode: Int?,
    ) {
        companion object {
            fun completed() = SpeechResult(AnnouncementStatus.COMPLETED, PLAYBACK_COMPLETED, null, null)

            fun failed(errorCode: Int, message: String) = SpeechResult(
                AnnouncementStatus.FAILED,
                PLAYBACK_ERROR,
                message,
                errorCode,
            )

            fun interrupted(message: String, playbackStatus: String = PLAYBACK_INTERRUPTED) = SpeechResult(
                AnnouncementStatus.INTERRUPTED_UNCERTAIN,
                playbackStatus,
                message,
                null,
            )
        }
    }

    companion object {
        private const val CEDAR_TEST_TEXT = "Faala jogador. Seu próximo cliente é o Pedro. O corte está marcado para as duas e meia da tarde."
        const val ACTION_PROCESS_QUEUE = "br.com.saviobarbearia.action.PROCESS_QUEUE"
        const val ACTION_STOP = "br.com.saviobarbearia.action.STOP_ANNOUNCEMENT"
        const val ACTION_PLAYBACK_STATE = "br.com.saviobarbearia.action.PLAYBACK_STATE"
        const val EXTRA_UTTERANCE_ID = "extra_utterance_id"
        const val EXTRA_PLAYBACK_STATUS = "extra_playback_status"
        const val EXTRA_ERROR_CODE = "extra_error_code"

        private const val TAG = "AnnouncementQueue"
        private const val CHANNEL_ID = "announcement_playback"
        private const val NOTIFICATION_ID = 4101
        private const val REQUEST_OPEN_APP = 4102
        private const val REQUEST_STOP_PLAYBACK = 4103
        private const val PLAYBACK_SPEAKING = "SPEAKING"
        private const val PLAYBACK_QUEUED = "QUEUED"
        private const val PLAYBACK_FOCUS_DENIED = "FOCUS_DENIED"
        private const val PLAYBACK_FOCUS_LOST = "FOCUS_LOST"
        private const val PLAYBACK_COMPLETED = "COMPLETED"
        private const val PLAYBACK_INTERRUPTED = "INTERRUPTED"
        private const val PLAYBACK_ERROR = "ERROR"
    }
}
