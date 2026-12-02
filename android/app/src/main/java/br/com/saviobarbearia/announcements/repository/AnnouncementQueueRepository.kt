package br.com.saviobarbearia.announcements.repository

import androidx.room.withTransaction
import br.com.saviobarbearia.announcements.domain.ANNOUNCEMENT_TTL_MILLIS
import br.com.saviobarbearia.announcements.domain.AnnouncementEvent
import br.com.saviobarbearia.announcements.domain.AnnouncementStatus
import br.com.saviobarbearia.announcements.domain.NewAnnouncement
import br.com.saviobarbearia.core.database.AnnouncementEntity
import br.com.saviobarbearia.core.database.AnnouncementQueueDao
import br.com.saviobarbearia.core.database.BarbeariaDatabase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AnnouncementQueueRepository(
    private val database: BarbeariaDatabase,
    private val dao: AnnouncementQueueDao,
) {
    val recentEvents: Flow<List<AnnouncementEvent>> = dao.observeRecent().map { rows ->
        rows.map(AnnouncementEntity::toDomain)
    }

    val pendingCount: Flow<Int> = dao.observePendingCount()

    val statusCounts: Flow<Map<AnnouncementStatus, Int>> = dao.observeStatusCounts().map { rows ->
        rows.associate { row -> row.status to row.count }
    }

    val latestError: Flow<AnnouncementEvent?> = dao.observeLatestError().map { row ->
        row?.toDomain()
    }

    suspend fun enqueue(events: List<NewAnnouncement>): Int {
        if (events.isEmpty()) return 0
        return dao.insertAll(events.map(AnnouncementEntity::fromNew)).count { rowId -> rowId != -1L }
    }

    suspend fun claimNextAvailable(now: Long = System.currentTimeMillis()): AnnouncementEvent? =
        database.withTransaction {
            dao.expirePending(now)
            val candidate = dao.findNextAvailable(now) ?: return@withTransaction null
            val claimed = dao.markPlaying(candidate.eventId, now)
            if (claimed == 0) return@withTransaction null
            candidate.copy(
                status = AnnouncementStatus.PLAYING,
                attemptCount = candidate.attemptCount + 1,
                updatedAtMillis = now,
                lastError = null,
            ).toDomain()
        }

    suspend fun expirePending(now: Long = System.currentTimeMillis()): Int = dao.expirePending(now)

    suspend fun nextAvailableAt(now: Long = System.currentTimeMillis()): Long? = dao.nextAvailableAt(now)

    suspend fun finish(
        eventId: String,
        status: AnnouncementStatus,
        error: String? = null,
        now: Long = System.currentTimeMillis(),
    ): Boolean {
        return dao.finishPlaying(eventId, status, error, now) > 0
    }

    suspend fun recoverInterrupted(now: Long = System.currentTimeMillis()): Int = dao.recoverInterrupted(now)

    suspend fun retry(eventId: String, now: Long = System.currentTimeMillis()): Boolean =
        dao.retry(eventId, now, now + ANNOUNCEMENT_TTL_MILLIS) > 0
}
