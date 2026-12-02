package br.com.saviobarbearia.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [AnnouncementEntity::class],
    version = 1,
    exportSchema = true,
)
@TypeConverters(AnnouncementStatusConverter::class)
abstract class BarbeariaDatabase : RoomDatabase() {
    abstract fun announcementQueueDao(): AnnouncementQueueDao
}

object BarbeariaDatabaseProvider {
    @Volatile
    private var instance: BarbeariaDatabase? = null

    fun get(context: Context): BarbeariaDatabase = instance ?: synchronized(this) {
        instance ?: Room.databaseBuilder(
            context.applicationContext,
            BarbeariaDatabase::class.java,
            DATABASE_NAME,
        ).build().also { instance = it }
    }

    private const val DATABASE_NAME = "savio_barbearia.db"
}
