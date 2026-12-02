package br.com.saviobarbearia.announcements.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import android.util.Log
import br.com.saviobarbearia.BuildConfig
import br.com.saviobarbearia.R
import br.com.saviobarbearia.announcements.domain.RemoteAnnouncementParser
import br.com.saviobarbearia.app.BarbeariaApplication
import br.com.saviobarbearia.app.MainActivity
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking

class AnnouncementMessagingService : FirebaseMessagingService() {
    override fun onRegistered(installationId: String) {
        getSharedPreferences("fcm_probe", MODE_PRIVATE).edit()
            .putString("installation_id", installationId)
            .putLong("registered_at", System.currentTimeMillis())
            .remove("unregistered_at")
            .commit()
    }

    override fun onUnregistered(installationId: String) {
        getSharedPreferences("fcm_probe", MODE_PRIVATE).edit()
            .remove("installation_id")
            .putLong("unregistered_at", System.currentTimeMillis())
            .commit()
    }

    override fun onMessageReceived(message: RemoteMessage) {
        val now = System.currentTimeMillis()
        val isProbe = BuildConfig.DEBUG && message.data.containsKey("probeId") &&
            !message.data.containsKey("type")
        val result = if (isProbe) {
            "Mensagem de teste recebida."
        } else {
            try {
                val event = RemoteAnnouncementParser.parse(message.data)
                val repository = (application as BarbeariaApplication).announcementQueueRepository
                val inserted = runBlocking(Dispatchers.IO) { repository.enqueue(listOf(event)) }
                when {
                    inserted == 0 -> "Evento duplicado; fila preservada."
                    event.expiresAtMillis <= now -> "Evento salvo com validade vencida; não será falado."
                    else -> requestPlayback(message.priority)
                }
            } catch (_: IllegalArgumentException) {
                "Evento rejeitado: dados inválidos."
            } catch (_: Exception) {
                "Falha ao salvar evento na fila."
            }
        }
        val id = message.data["eventId"]?.trim() ?: message.data["probeId"] ?: message.messageId.orEmpty()
        getSharedPreferences("fcm_probe", MODE_PRIVATE).edit()
            .putString("last_id", id.take(128))
            .putLong("received_at", now)
            .putString("last_result", result)
            .commit()

        val logId = id.take(128).replace(Regex("[\\r\\n\\t]"), "_")
        Log.i("AnnouncementTrace", "fcm_received eventId=$logId result=$result")

        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(NotificationChannel(
            "fcm_probe", "Recebimento de eventos", NotificationManager.IMPORTANCE_DEFAULT,
        ))
        if (!manager.areNotificationsEnabled()) return
        val openApp = PendingIntent.getActivity(this, 4201,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        manager.notify(4201, Notification.Builder(this, "fcm_probe")
            .setSmallIcon(R.drawable.ic_notification_voice)
            .setContentTitle(if (isProbe) "Teste Firebase recebido" else "Evento Firebase recebido")
            .setContentText(result)
            .setContentIntent(openApp)
            .setAutoCancel(true)
            .build())
    }

    private fun requestPlayback(priority: Int): String {
        val pending = "Anúncio pendente. Abra o app e toque em Processar pendentes."
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && priority != RemoteMessage.PRIORITY_HIGH) {
            return pending
        }
        val intent = Intent(this, AnnouncementPlaybackService::class.java)
            .setAction(AnnouncementPlaybackService.ACTION_PROCESS_QUEUE)
        return try {
            if (startForegroundService(intent) == null) pending
            else "Anúncio salvo; reprodução solicitada. Se continuar pendente, abra o app."
        } catch (_: IllegalStateException) {
            pending
        } catch (_: SecurityException) {
            pending
        }
    }
}
