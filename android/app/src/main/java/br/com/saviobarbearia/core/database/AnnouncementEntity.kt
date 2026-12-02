package br.com.saviobarbearia.core.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import br.com.saviobarbearia.announcements.domain.AnnouncementEvent
import br.com.saviobarbearia.announcements.domain.AnnouncementStatus
import br.com.saviobarbearia.announcements.domain.NewAnnouncement

@Entity(tableName = "announcement_events")
data class AnnouncementEntity(
    @PrimaryKey
    val eventId: String,
    val text: String,
    val createdAtMillis: Long,
    val availableAtMillis: Long,
    val expiresAtMillis: Long,
    val status: AnnouncementStatus,
    val attemptCount: Int,
    val lastError: String?,
    val updatedAtMillis: Long,
    val resolvedAtMillis: Long?,
) {
    fun toDomain() = AnnouncementEvent(
        eventId = eventId,
        text = text,
        createdAtMillis = createdAtMillis,
        availableAtMillis = availableAtMillis,
        expiresAtMillis = expiresAtMillis,
        status = status,
        attemptCount = attemptCount,
        lastError = lastError,
        updatedAtMillis = updatedAtMillis,
    )

    companion object {
        fun fromNew(event: NewAnnouncement) = AnnouncementEntity(
            eventId = event.eventId,
            text = event.text,
            createdAtMillis = event.createdAtMillis,
            availableAtMillis = event.availableAtMillis,
            expiresAtMillis = event.expiresAtMillis,
            status = AnnouncementStatus.PENDING,
            attemptCount = 0,
            lastError = null,
            updatedAtMillis = event.createdAtMillis,
            resolvedAtMillis = null,
        )
    }
}

class AnnouncementStatusConverter {
    @TypeConverter
    fun fromStatus(status: AnnouncementStatus): String = status.name

    @TypeConverter
    fun toStatus(value: String): AnnouncementStatus = AnnouncementStatus.valueOf(value)
}
