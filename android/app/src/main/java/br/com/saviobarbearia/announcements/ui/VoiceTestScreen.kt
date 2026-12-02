package br.com.saviobarbearia.announcements.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import br.com.saviobarbearia.BuildConfig
import br.com.saviobarbearia.R
import br.com.saviobarbearia.announcements.domain.AnnouncementEvent
import br.com.saviobarbearia.announcements.domain.AnnouncementStatus
import br.com.saviobarbearia.announcements.viewmodel.SpeechPlaybackStatus
import br.com.saviobarbearia.announcements.viewmodel.VoiceAvailability
import br.com.saviobarbearia.announcements.viewmodel.VoiceTestViewModel
import br.com.saviobarbearia.diagnostics.ui.DeviceDiagnosticsCard

@Composable
fun VoiceTestScreen() {
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 28.dp),
        verticalArrangement = Arrangement.spacedBy(28.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                modifier = Modifier.size(48.dp),
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFFF4F0E9),
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_savio_brand_mark),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(4.dp),
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleMedium,
                    fontFamily = FontFamily(Font(R.font.poppins_semibold, FontWeight.SemiBold)),
                    fontWeight = FontWeight.SemiBold,
                    color = colors.onBackground,
                )
                Text(
                    text = stringResource(R.string.voice_screen_brand_caption),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = stringResource(R.string.voice_screen_title),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = colors.onBackground,
            )
            Text(
                text = stringResource(R.string.voice_screen_subtitle),
                style = MaterialTheme.typography.bodyLarge,
                color = colors.onSurfaceVariant,
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = colors.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = colors.secondaryContainer,
                ) {
                    Text(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        text = stringResource(R.string.voice_example_label),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.onSecondaryContainer,
                    )
                }

                Text(
                    text = stringResource(R.string.voice_example_announcement),
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.onSurface,
                )

                HorizontalDivider(color = colors.outlineVariant)

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Surface(
                        modifier = Modifier.size(10.dp),
                        shape = CircleShape,
                        color = colors.primary,
                    ) {}
                    Text(
                        text = stringResource(R.string.voice_example_time),
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.onSurfaceVariant,
                    )
                }
            }
        }

        if (BuildConfig.DEBUG) {
            val voiceViewModel: VoiceTestViewModel = viewModel()
            val voiceState = voiceViewModel.uiState
            val sampleAnnouncement = stringResource(R.string.voice_example_announcement)
            val context = LocalContext.current
            var pendingPermissionAction by remember { mutableStateOf<(() -> Unit)?>(null) }
            val notificationPermissionRequest = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestPermission(),
            ) {
                val action = pendingPermissionAction
                pendingPermissionAction = null
                action?.invoke()
            }

            val runWithNotificationPermission: (() -> Unit) -> Unit = { action ->
                if (
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                    context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) !=
                    PackageManager.PERMISSION_GRANTED
                ) {
                    pendingPermissionAction = action
                    notificationPermissionRequest.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    action()
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = stringResource(voiceState.availability.statusStringResource()),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                )
                voiceState.speechPlaybackStatus.message(voiceState.speechErrorCode)?.let { message ->
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (voiceState.speechPlaybackStatus in setOf(
                                SpeechPlaybackStatus.ERROR,
                                SpeechPlaybackStatus.FOCUS_DENIED,
                                SpeechPlaybackStatus.FOCUS_LOST,
                            )
                        ) {
                            MaterialTheme.colorScheme.error
                        } else {
                            colors.primary
                        },
                    )
                }
                DeviceDiagnosticsCard(ttsAvailability = voiceState.availability)
                Button(
                    onClick = {
                        runWithNotificationPermission {
                            voiceViewModel.speakSample(sampleAnnouncement)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    enabled = voiceState.availability == VoiceAvailability.READY_PT_BR,
                ) {
                    Text(
                        text = stringResource(R.string.voice_debug_button),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                OutlinedButton(
                    onClick = {
                        runWithNotificationPermission {
                            voiceViewModel.scheduleSample(sampleAnnouncement)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    enabled = voiceState.availability == VoiceAvailability.READY_PT_BR,
                ) {
                    Text(stringResource(R.string.voice_debug_delayed_button))
                }
                OutlinedButton(
                    onClick = {
                        runWithNotificationPermission(voiceViewModel::enqueueDebugBatch)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    enabled = voiceState.availability == VoiceAvailability.READY_PT_BR,
                ) {
                    Text(stringResource(R.string.voice_queue_add_batch))
                }
                OutlinedButton(
                    onClick = voiceViewModel::savePendingPersistenceProbe,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    enabled = voiceState.pendingCount == 0 && voiceState.speechPlaybackStatus !in setOf(
                        SpeechPlaybackStatus.QUEUED,
                        SpeechPlaybackStatus.SCHEDULED,
                        SpeechPlaybackStatus.SPEAKING,
                    ),
                ) {
                    Text(stringResource(R.string.voice_queue_save_probe))
                }
                OutlinedButton(
                    onClick = { voiceViewModel.resendLastDebugBatch() },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    enabled = voiceState.hasLastDebugBatch,
                ) {
                    Text(stringResource(R.string.voice_queue_resend_batch))
                }
                OutlinedButton(
                    onClick = {
                        runWithNotificationPermission(voiceViewModel::processPending)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    enabled = voiceState.pendingCount > 0,
                ) {
                    Text(stringResource(R.string.voice_queue_process_pending, voiceState.pendingCount))
                }
                voiceState.queueMessage?.let { message ->
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.primary,
                    )
                }
                if (voiceState.speechPlaybackStatus in setOf(
                        SpeechPlaybackStatus.QUEUED,
                        SpeechPlaybackStatus.SCHEDULED,
                        SpeechPlaybackStatus.SPEAKING,
                    )
                ) {
                    OutlinedButton(
                        onClick = voiceViewModel::stopSample,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                    ) {
                        Text(stringResource(R.string.voice_debug_stop_button))
                    }
                }
                Text(
                    text = stringResource(R.string.voice_debug_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )

                HorizontalDivider(color = colors.outlineVariant)
                Text(
                    text = stringResource(R.string.voice_queue_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.onSurface,
                )
                Text(
                    text = stringResource(R.string.voice_queue_pending_count, voiceState.pendingCount),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                )
                if (voiceState.recentEvents.isEmpty()) {
                    Text(
                        text = stringResource(R.string.voice_queue_empty),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                } else {
                    voiceState.recentEvents.take(20).forEach { event ->
                        QueueEventRow(event = event, onRetry = { voiceViewModel.retry(event.eventId) })
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))
    }
}

@Composable
private fun QueueEventRow(event: AnnouncementEvent, onRetry: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.surfaceVariant, RoundedCornerShape(14.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = stringResource(event.status.labelResource()),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = if (event.status in setOf(AnnouncementStatus.FAILED, AnnouncementStatus.INTERRUPTED_UNCERTAIN)) {
                colors.error
            } else {
                colors.onSurfaceVariant
            },
        )
        Text(
            text = event.text,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurface,
        )
        Text(
            text = event.eventId,
            style = MaterialTheme.typography.labelSmall,
            color = colors.onSurfaceVariant,
        )
        if (event.attemptCount > 0) {
            Text(
                text = stringResource(R.string.voice_queue_attempts, event.attemptCount),
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant,
            )
        }
        if (event.status in setOf(AnnouncementStatus.FAILED, AnnouncementStatus.INTERRUPTED_UNCERTAIN)) {
            OutlinedButton(onClick = onRetry, shape = RoundedCornerShape(12.dp)) {
                Text(stringResource(R.string.voice_queue_retry))
            }
        }
    }
}

@Composable
private fun AnnouncementStatus.labelResource(): Int = when (this) {
    AnnouncementStatus.PENDING -> R.string.voice_queue_status_pending
    AnnouncementStatus.PLAYING -> R.string.voice_queue_status_playing
    AnnouncementStatus.COMPLETED -> R.string.voice_queue_status_completed
    AnnouncementStatus.FAILED -> R.string.voice_queue_status_failed
    AnnouncementStatus.INTERRUPTED_UNCERTAIN -> R.string.voice_queue_status_uncertain
    AnnouncementStatus.EXPIRED -> R.string.voice_queue_status_expired
}

@Composable
private fun VoiceAvailability.statusStringResource(): Int = when (this) {
    VoiceAvailability.INITIALIZING -> R.string.voice_tts_initializing
    VoiceAvailability.READY_PT_BR -> R.string.voice_tts_ready
    VoiceAvailability.LANGUAGE_ONLY -> R.string.voice_tts_language_only
    VoiceAvailability.MISSING_DATA -> R.string.voice_tts_missing_data
    VoiceAvailability.NOT_SUPPORTED -> R.string.voice_tts_not_supported
    VoiceAvailability.ENGINE_ERROR -> R.string.voice_tts_engine_error
}

@Composable
private fun SpeechPlaybackStatus.message(errorCode: Int?): String? = when (this) {
    SpeechPlaybackStatus.IDLE -> null
    SpeechPlaybackStatus.QUEUED -> stringResource(R.string.voice_speech_queued)
    SpeechPlaybackStatus.SCHEDULED -> stringResource(R.string.voice_speech_scheduled)
    SpeechPlaybackStatus.SPEAKING -> stringResource(R.string.voice_speech_speaking)
    SpeechPlaybackStatus.COMPLETED -> stringResource(R.string.voice_speech_completed)
    SpeechPlaybackStatus.INTERRUPTED -> stringResource(R.string.voice_speech_interrupted)
    SpeechPlaybackStatus.FOCUS_DENIED -> stringResource(R.string.voice_speech_focus_denied)
    SpeechPlaybackStatus.FOCUS_LOST -> stringResource(R.string.voice_speech_focus_lost)
    SpeechPlaybackStatus.ERROR -> stringResource(
        R.string.voice_speech_error,
        errorCode ?: -1,
    )
}
