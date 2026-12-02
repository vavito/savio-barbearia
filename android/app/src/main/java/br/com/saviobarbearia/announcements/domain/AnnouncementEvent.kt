package br.com.saviobarbearia.announcements.domain

enum class AnnouncementStatus {
    PENDING,
    PLAYING,
    COMPLETED,
    FAILED,
    INTERRUPTED_UNCERTAIN,
    EXPIRED,
}

data class AnnouncementEvent(
    val eventId: String,
    val text: String,
    val createdAtMillis: Long,
    val availableAtMillis: Long,
    val expiresAtMillis: Long,
    val status: AnnouncementStatus,
    val attemptCount: Int,
    val lastError: String?,
    val updatedAtMillis: Long,
)

data class NewAnnouncement(
    val eventId: String,
    val text: String,
    val createdAtMillis: Long,
    val availableAtMillis: Long,
    val expiresAtMillis: Long,
)

const val ANNOUNCEMENT_TTL_MILLIS: Long = 30 * 60 * 1000L
