package com.example.brawlhub.backendconnection

import android.content.Context
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.brawlhub.backendconnection.backendmodels.ClanSearchResult
import com.example.brawlhub.data.PlayerActivitySnapshot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ClanUpdateWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    private val brawlhallaService = RetrofitClient.instance
    private val repository = Repository(context, brawlhallaService)

    @RequiresApi(Build.VERSION_CODES.O)
    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            val bookmarkedClans = repository.loadBookmarkedClans()

            for (clan in bookmarkedClans) {
                val currentPlayers = repository.getClanPlayers(clan.clanId)
                val previousSnapshot = repository.loadClanSnapshot(clan.clanId)
                    .associateBy { it.brawlhallaId }

                val updatedSnapshot = repository.compareSnapshots(currentPlayers, previousSnapshot)
                repository.saveClanSnapshot(clan.clanId, updatedSnapshot)

                val inactivePlayers = updatedSnapshot.filter { it.inactiveDays >= 7 }
                val lowContributors = repository.findLowContributors(updatedSnapshot)

                println("Clan ${clan.clanName}: ${inactivePlayers.size} inactive, ${lowContributors.size} low contributors")
            }


            Result.success()
        } catch (e: Exception) {
            e.printStackTrace()
            Result.retry()
        }
    }
}
