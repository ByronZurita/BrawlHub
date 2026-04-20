package com.example.brawlhub.backendconnection

import android.util.Log
import com.example.brawlhub.backendconnection.backendmodels.ClanPlayersResponse
import com.example.brawlhub.backendconnection.backendmodels.ClanSearchResult
import com.example.brawlhub.backendconnection.backendmodels.NewsItem
import com.example.brawlhub.backendconnection.backendmodels.PatchResponse
import android.content.Context
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.brawlhub.backendconnection.backendmodels.ClanInfoResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import com.example.brawlhub.data.PlayerActivitySnapshot
import com.google.gson.Gson
import java.time.Instant

val BOOKMARKED_CLANS_KEY = stringSetPreferencesKey("bookmarked_clans")
val Context.dataStore by preferencesDataStore(name = "bookmarks")


class Repository(
    private val context: Context,
    private val brawlhallaService: BrawlhallaService
) {

    /** Bookmarks functions (DO NOT CHANGE) */
    private val _bookmarkedClans = MutableStateFlow<List<ClanSearchResult>>(emptyList())
    val bookmarkedClans: StateFlow<List<ClanSearchResult>> = _bookmarkedClans

    suspend fun addBookmark(clan: ClanSearchResult) {
        context.dataStore.edit { prefs ->
            val current = prefs[BOOKMARKED_CLANS_KEY] ?: emptySet()
            prefs[BOOKMARKED_CLANS_KEY] = current + "${clan.clanId}|${clan.clanName}"
        }
        _bookmarkedClans.value = (_bookmarkedClans.value + clan).distinctBy { it.clanId }
    }

    suspend fun removeBookmark(clanId: Int) {
        context.dataStore.edit { prefs ->
            val current = prefs[BOOKMARKED_CLANS_KEY] ?: emptySet()
            prefs[BOOKMARKED_CLANS_KEY] = current - clanId.toString()
        }
        _bookmarkedClans.value = _bookmarkedClans.value.filter { it.clanId != clanId }
    }
    suspend fun loadBookmarkedClans(): List<ClanSearchResult> {
        val entries = context.dataStore.data.first()[BOOKMARKED_CLANS_KEY] ?: emptySet()
        val bookmarkedList = mutableListOf<ClanSearchResult>()

        for (entry in entries) {
            val parts = entry.split("|")
            if (parts.size != 2) continue

            val id = parts[0].toIntOrNull() ?: continue
            val name = parts[1]

            try {
                val result = brawlhallaService.searchClan(name).firstOrNull()
                if (result != null && result.clanId == id) {
                    bookmarkedList.add(result)
                }
            } catch (e: Exception) {
                Log.e("Repository", "Failed to reload bookmark $id ($name)", e)
            }
        }

        val distinctList = bookmarkedList.distinctBy { it.clanId }
        _bookmarkedClans.value = distinctList
        return distinctList // ✅ now it returns the list
    }
    // End of bookmarks






    /** Inactivity functions */
    // Load last snapshot for a clan
    suspend fun saveClanSnapshot(clanId: Int, snapshots: List<PlayerActivitySnapshot>) {
        val key = stringSetPreferencesKey("clan_${clanId}_snapshots")
        context.dataStore.edit { prefs ->
            val jsonSet = snapshots.map { Gson().toJson(it) }.toSet()
            prefs[key] = jsonSet
        }
    }

    suspend fun loadClanSnapshot(clanId: Int): List<PlayerActivitySnapshot> {
        val key = stringSetPreferencesKey("clan_${clanId}_snapshots")
        val jsonSet = context.dataStore.data.first()[key] ?: emptySet()
        return jsonSet.mapNotNull { json ->
            try {
                Gson().fromJson(json, PlayerActivitySnapshot::class.java)
            } catch (e: Exception) {
                Log.e("Repository", "Failed to parse snapshot", e)
                null
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun compareSnapshots(
        currentPlayers: List<ClanPlayersResponse>,
        previousSnapshot: Map<Int, PlayerActivitySnapshot>
    ): List<PlayerActivitySnapshot> {
        val now = Instant.now().epochSecond // current time in seconds

        return currentPlayers.map { player ->
            // Normalize joinDate to seconds if in milliseconds
            val joinDateSeconds = if (player.joinDate > 1_000_000_000_000) {
                player.joinDate / 1000
            } else {
                player.joinDate
            }

            val previous = previousSnapshot[player.brawlhallaId]

            // Determine last active timestamp
            val lastActive = when {
                previous != null && player.xp > (previous.xp ?: 0) -> now // gained XP → active now
                previous != null -> previous.lastActiveTimestamp // no XP gain → keep previous
                else -> now // new player → treat as active now
            }

            // Calculate inactive days
            val inactiveDays = ((now - lastActive) / 86400).toInt()

            PlayerActivitySnapshot(
                brawlhallaId = player.brawlhallaId,
                name = player.name,
                rank = player.rank,
                xp = player.xp,
                joinDate = joinDateSeconds,
                lastActiveTimestamp = lastActive,
                inactiveDays = inactiveDays,
                previousXp = previous?.xp,
                lastSnapshotTimestamp = now
            )
        }
    }



    // Optional: find low contributors
    fun findLowContributors(
        snapshots: List<PlayerActivitySnapshot>,
        minDailyXp: Int = 500
    ): List<PlayerActivitySnapshot> {
        return snapshots.filter { snapshot ->
            val xpGained = snapshot.xp - (snapshot.previousXp ?: 0)
            xpGained in 1 until minDailyXp
        }
    }










    /** BrawlhallaService Functions (DO NOT CHANGE) */

    suspend fun getLatestNews(count: Int = 20): List<NewsItem> {
        return brawlhallaService.getNews(count)
    }

    suspend fun getCurrentPatch(): PatchResponse? {
        val patches = brawlhallaService.getLatestPatch()
        return patches.firstOrNull { it.current }
    }

    suspend fun searchClan(name: String): List<ClanSearchResult> {
        return brawlhallaService.searchClan(name)
    }

    suspend fun getClanInfo(clanId: Int, patchId: Int): ClanInfoResponse {
        Log.d("Repository", "Fetching clan info: clanId=$clanId patch=$patchId")
        return brawlhallaService.getClanInfo(clanId, patchId)
    }

    suspend fun getClanPlayers(clanId: Int): List<ClanPlayersResponse> {
        return brawlhallaService.getClanPlayers(clanId)
    }

    suspend fun updateClan(clanId: Int): Boolean {
        return try {
            val response = brawlhallaService.updateClan(clanId)
            val text = response.string().trim()
            text.equals("ok", ignoreCase = true)
        } catch (e: Exception) {
            Log.e("Repository", "Error updating clan $clanId", e)
            false
        }
    }

    suspend fun getTopClans(): List<ClanSearchResult> {
        return brawlhallaService.getTopClans()
    }
}
