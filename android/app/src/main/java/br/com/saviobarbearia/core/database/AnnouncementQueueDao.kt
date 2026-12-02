package br.com.saviobarbearia.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AnnouncementQueueDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(events: List<AnnouncementEntity>): List<Long>

    @Query(
        """
        SELECT * FROM announcement_events
        ORDER BY
            CASE WHEN status IN ('PENDING', 'PLAYING') THEN 0 ELSE 1 END ASC,
            CASE WHEN status IN ('PENDING', 'PLAYING') THEN createdAtMillis END ASC,
            updatedAtMillis DESC
        LIMIT 30
        """,
    )
    fun observeRecent(): Flow<List<AnnouncementEntity>>

    @Query("SELECT COUNT(*) FROM announcement_events WHERE status = 'PENDING'")
    fun observePendingCount(): Flow<Int>

    @Query("SELECT status, COUNT(*) AS count FROM announcement_events GROUP BY status")
    fun observeStatusCounts(): Flow<List<AnnouncementStatusCount>>

    @Query("SELECT * FROM announcement_events WHERE status IN ('FAILED', 'INTERRUPTED_UNCERTAIN') AND lastError IS NOT NULL ORDER BY updatedAtMillis DESC LIMIT 1")
    fun observeLatestError(): Flow<AnnouncementEntity?>

    @Query("UPDATE announcement_events SET status = 'EXPIRED', lastError = 'expired', updatedAtMillis = :now, resolvedAtMillis = :now WHERE status = 'PENDING' AND expiresAtMillis <= :now")
    suspend fun expirePending(now: Long): Int

    @Query("SELECT * FROM announcement_events WHERE status = 'PENDING' AND availableAtMillis <= :now AND expiresAtMillis > :now ORDER BY createdAtMillis ASC, eventId ASC LIMIT 1")
    suspend fun findNextAvailable(now: Long): AnnouncementEntity?

    @Query("UPDATE announcement_events SET status = 'PLAYING', attemptCount = attemptCount + 1, lastError = NULL, updatedAtMillis = :now, resolvedAtMillis = NULL WHERE eventId = :eventId AND status = 'PENDING'")
    suspend fun markPlaying(eventId: String, now: Long): Int

    @Query("SELECT MIN(availableAtMillis) FROM announcement_events WHERE status = 'PENDING' AND availableAtMillis > :now AND expiresAtMillis > :now")
    suspend fun nextAvailableAt(now: Long): Long?

    @Query("UPDATE announcement_events SET status = :status, lastError = :error, updatedAtMillis = :now, resolvedAtMillis = :now WHERE eventId = :eventId AND status = 'PLAYING'")
    suspend fun finishPlaying(eventId: String, status: br.com.saviobarbearia.announcements.domain.AnnouncementStatus, error: String?, now: Long): Int

    @Query("UPDATE announcement_events SET status = 'INTERRUPTED_UNCERTAIN', lastError = 'process stopped while speaking', updatedAtMillis = :now, resolvedAtMillis = :now WHERE status = 'PLAYING'")
    suspend fun recoverInterrupted(now: Long): Int

    @Query("UPDATE announcement_events SET status = 'PENDING', availableAtMillis = :now, expiresAtMillis = :expiresAt, lastError = NULL, updatedAtMillis = :now, resolvedAtMillis = NULL WHERE eventId = :eventId AND status IN ('FAILED', 'INTERRUPTED_UNCERTAIN')")
    suspend fun retry(eventId: String, now: Long, expiresAt: Long): Int
}

data class AnnouncementStatusCount(
    val status: br.com.saviobarbearia.announcements.domain.AnnouncementStatus,
    val count: Int,
)
