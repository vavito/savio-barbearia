package br.com.saviobarbearia.diagnostics.ui

import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.delay
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import br.com.saviobarbearia.R
import br.com.saviobarbearia.announcements.domain.AnnouncementStatus
import br.com.saviobarbearia.announcements.viewmodel.VoiceAvailability
import br.com.saviobarbearia.diagnostics.viewmodel.DeviceDiagnosticsViewModel

@Composable
fun DeviceDiagnosticsCard(ttsAvailability: VoiceAvailability) {
    val viewModel: DeviceDiagnosticsViewModel = viewModel()
    val state = viewModel.uiState
    val colors = MaterialTheme.colorScheme
    val counts = state.queueCounts

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(R.string.diagnostics_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = colors.onSurface,
            )
            Text(stringResource(R.string.diagnostics_device, state.device))
            Text(stringResource(R.string.diagnostics_android, state.androidRelease, state.apiLevel))
            Text(stringResource(R.string.diagnostics_app_version, state.appVersion))
            Text(state.fcmStatus, style = MaterialTheme.typography.bodySmall)
            Text(state.fcmReceipt, style = MaterialTheme.typography.bodySmall)
            OutlinedButton(onClick = viewModel::refreshFcm) {
                Text("Atualizar diagnóstico FCM")
            }
            CedarPreviewButton()
            Text(
                stringResource(
                    R.string.diagnostics_tts,
                    stringResource(ttsAvailability.statusResource()),
                ),
            )
            Text(
                stringResource(
                    R.string.diagnostics_notifications,
                    stringResource(
                        when (state.notificationsEnabled) {
                            true -> R.string.diagnostics_enabled
                            false -> R.string.diagnostics_disabled
                            null -> R.string.diagnostics_checking
                        },
                    ),
                ),
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
            Text(
                stringResource(R.string.diagnostics_queue_total, counts.values.sum()),
                fontWeight = FontWeight.Medium,
            )
            Text(
                stringResource(
                    R.string.diagnostics_queue_breakdown,
                    counts[AnnouncementStatus.PENDING] ?: 0,
                    counts[AnnouncementStatus.PLAYING] ?: 0,
                    counts[AnnouncementStatus.COMPLETED] ?: 0,
                    counts[AnnouncementStatus.FAILED] ?: 0,
                    counts[AnnouncementStatus.INTERRUPTED_UNCERTAIN] ?: 0,
                    counts[AnnouncementStatus.EXPIRED] ?: 0,
                ),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
            Text(
                text = state.lastError?.lastError?.let { error ->
                    stringResource(R.string.diagnostics_last_error, error)
                } ?: stringResource(R.string.diagnostics_no_error),
                style = MaterialTheme.typography.bodySmall,
                color = if (state.lastError == null) colors.onSurfaceVariant else colors.error,
            )
            OutlinedButton(
                onClick = viewModel::refreshNotificationStatus,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
            ) {
                Text(stringResource(R.string.diagnostics_refresh))
            }
        }
    }
}

@Composable
internal fun CedarPreviewButton(
    modifier: Modifier = Modifier,
    label: String = "Ouvir Cedar",
    filled: Boolean = false,
    onPlaybackPosition: ((Int) -> Unit)? = null,
) {
    val context = LocalContext.current
    val clip = remember(context) {
        context.resources.getIdentifier("cedar_preview", "raw", context.packageName)
    }
    if (clip == 0) return

    val audioManager = remember(context) { context.getSystemService(AudioManager::class.java) }
    var player by remember { mutableStateOf<MediaPlayer?>(null) }
    var focus by remember { mutableStateOf<AudioFocusRequest?>(null) }
    var error by remember { mutableStateOf(false) }
    fun stop() {
        player?.release()
        player = null
        focus?.let(audioManager::abandonAudioFocusRequest)
        focus = null
        onPlaybackPosition?.invoke(-1)
    }
    DisposableEffect(audioManager) {
        onDispose { stop() }
    }
    val activePlayer = player
    LaunchedEffect(activePlayer) {
        if (activePlayer == null || onPlaybackPosition == null) return@LaunchedEffect
        while (player === activePlayer) {
            onPlaybackPosition(activePlayer.currentPosition)
            delay(16)
        }
    }
    val activate: () -> Unit = {
        if (player != null) {
            stop()
        } else {
            error = false
            val attributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build()
            val request = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
                .setAudioAttributes(attributes)
                .setOnAudioFocusChangeListener { if (it < 0) stop() }
                .build()
            runCatching {
                check(audioManager.requestAudioFocus(request) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED)
                focus = request
                val next = checkNotNull(MediaPlayer.create(context, clip, attributes, AudioManager.AUDIO_SESSION_ID_GENERATE))
                player = next
                next.setOnCompletionListener { stop() }
                next.setOnErrorListener { _, _, _ ->
                    error = true
                    stop()
                    true
                }
                next.start()
            }.onFailure {
                stop()
                error = true
            }
        }
    }
    val buttonLabel = if (player == null) label else "Parar prévia"
    if (filled) {
        Button(
            onClick = activate,
            modifier = modifier,
            shape = MaterialTheme.shapes.medium,
        ) {
            androidx.compose.animation.Crossfade(
                targetState = player != null,
                animationSpec = br.com.saviobarbearia.core.ui.theme.MotionTokens.fade(
                    br.com.saviobarbearia.core.ui.theme.MotionTokens.Instant,
                ),
                label = "Controle da prévia",
            ) { playing -> Text(if (playing) "⏸  Parar prévia" else "▶  $label") }
        }
    } else {
        OutlinedButton(onClick = activate, modifier = modifier) { Text(buttonLabel) }
    }
    if (error) Text("Não foi possível tocar a prévia.")
}

@Composable
private fun VoiceAvailability.statusResource(): Int = when (this) {
    VoiceAvailability.INITIALIZING -> R.string.voice_tts_initializing
    VoiceAvailability.READY_PT_BR -> R.string.voice_tts_ready
    VoiceAvailability.LANGUAGE_ONLY -> R.string.voice_tts_language_only
    VoiceAvailability.MISSING_DATA -> R.string.voice_tts_missing_data
    VoiceAvailability.NOT_SUPPORTED -> R.string.voice_tts_not_supported
    VoiceAvailability.ENGINE_ERROR -> R.string.voice_tts_engine_error
}
