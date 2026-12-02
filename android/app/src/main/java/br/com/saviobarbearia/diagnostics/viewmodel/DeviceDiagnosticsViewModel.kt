package br.com.saviobarbearia.diagnostics.viewmodel

import android.app.Application
import android.app.NotificationManager
import android.content.SharedPreferences
import android.os.Build
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import br.com.saviobarbearia.BuildConfig
import br.com.saviobarbearia.announcements.domain.AnnouncementEvent
import br.com.saviobarbearia.announcements.domain.AnnouncementStatus
import br.com.saviobarbearia.app.BarbeariaApplication
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import com.google.firebase.messaging.FirebaseMessaging
import java.text.DateFormat
import java.util.Date

data class DeviceDiagnosticsUiState(
    val device: String,
    val androidRelease: String,
    val apiLevel: Int,
    val appVersion: String,
    val notificationsEnabled: Boolean? = null,
    val queueCounts: Map<AnnouncementStatus, Int> = emptyMap(),
    val lastError: AnnouncementEvent? = null,
    val fcmStatus: String = "FCM: registro ainda não consultado.",
    val fcmReceipt: String = "Nenhuma mensagem FCM registrada.",
)

class DeviceDiagnosticsViewModel(application: Application) : AndroidViewModel(application) {
    private val fcmPreferences = application.getSharedPreferences("fcm_probe", Application.MODE_PRIVATE)
    private val fcmPreferenceListener = SharedPreferences.OnSharedPreferenceChangeListener { preferences, key ->
        if (key in setOf("installation_id", "registered_at", "unregistered_at", "received_at", "last_id", "last_result")) {
            updateFcmDiagnostic(preferences)
        }
    }

    var uiState by mutableStateOf(
        DeviceDiagnosticsUiState(
            device = "${Build.MANUFACTURER} ${Build.MODEL}".trim(),
            androidRelease = Build.VERSION.RELEASE,
            apiLevel = Build.VERSION.SDK_INT,
            appVersion = BuildConfig.VERSION_NAME,
        ),
    )
        private set

    private val repository = (application as BarbeariaApplication).announcementQueueRepository

    init {
        fcmPreferences.registerOnSharedPreferenceChangeListener(fcmPreferenceListener)
        refreshNotificationStatus()
        refreshFcm()
        viewModelScope.launch {
            repository.statusCounts.collect { counts ->
                uiState = uiState.copy(queueCounts = counts)
            }
        }
        viewModelScope.launch {
            repository.latestError.collect { event ->
                uiState = uiState.copy(lastError = event)
            }
        }
    }

    fun refreshNotificationStatus() {
        val isEnabled = runCatching {
            getApplication<Application>()
                .getSystemService(NotificationManager::class.java)
                .areNotificationsEnabled()
        }.getOrDefault(false)
        uiState = uiState.copy(notificationsEnabled = isEnabled)
    }

    fun refreshFcm() {
        updateFcmDiagnostic(fcmPreferences)
        uiState = uiState.copy(fcmStatus = "FCM: solicitando registro e atualização do aparelho...")
        FirebaseMessaging.getInstance().register().addOnCompleteListener { task ->
            if (task.isSuccessful) {
                updateFcmDiagnostic(fcmPreferences)
                if (fcmPreferences.getString("installation_id", null) == null) {
                    uiState = uiState.copy(fcmStatus = "FCM: registro solicitado; aguardando confirmação do Firebase.")
                }
            } else {
                uiState = uiState.copy(fcmStatus = "FCM: falha no registro (${task.exception?.javaClass?.simpleName}).")
            }
        }
    }

    override fun onCleared() {
        fcmPreferences.unregisterOnSharedPreferenceChangeListener(fcmPreferenceListener)
        super.onCleared()
    }

    private fun updateFcmDiagnostic(preferences: SharedPreferences) {
        val registeredAt = preferences.getLong("registered_at", 0L)
        val hasInstallationId = preferences.getString("installation_id", null) != null
        val fcmStatus = when {
            hasInstallationId && registeredAt > 0L ->
                "FCM: aparelho registrado em ${DateFormat.getDateTimeInstance().format(Date(registeredAt))}; identificador salvo localmente."
            hasInstallationId -> "FCM: aparelho registrado; identificador salvo localmente."
            else -> "FCM: aguardando registro do aparelho."
        }
        val receivedAt = preferences.getLong("received_at", 0L)
        val receipt = if (receivedAt > 0L) {
            "Último FCM: ${preferences.getString("last_id", "")} em ${DateFormat.getDateTimeInstance().format(Date(receivedAt))}. ${preferences.getString("last_result", "")}"
        } else {
            "Nenhuma mensagem FCM registrada."
        }
        uiState = uiState.copy(fcmStatus = fcmStatus, fcmReceipt = receipt)
    }
}
