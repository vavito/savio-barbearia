package br.com.saviobarbearia.app

import android.app.Application
import br.com.saviobarbearia.announcements.repository.AnnouncementQueueRepository
import br.com.saviobarbearia.core.database.BarbeariaDatabaseProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking

class BarbeariaApplication : Application() {
    val announcementQueueRepository: AnnouncementQueueRepository by lazy {
        val database = BarbeariaDatabaseProvider.get(this)
        AnnouncementQueueRepository(database, database.announcementQueueDao())
    }

    override fun onCreate() {
        super.onCreate()
        // A new app process cannot still be speaking. Convert rows left PLAYING by the old process
        // to an explicit uncertain result before either the UI or service acts on the queue.
        runBlocking(Dispatchers.IO) {
            announcementQueueRepository.recoverInterrupted()
        }
    }
}
