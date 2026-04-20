package com.example.brawlhub.viewmodels

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.brawlhub.backendconnection.Repository
import com.example.brawlhub.backendconnection.backendmodels.ClanInfoResponse
import com.example.brawlhub.backendconnection.backendmodels.ClanPlayersResponse
import com.example.brawlhub.data.PlayerActivitySnapshot
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.time.Instant

class ClanDetailViewModel(
    private val repository: Repository
) : ViewModel() {

    private val _clanInfo = MutableStateFlow<ClanInfoResponse?>(null)
    val clanInfo: StateFlow<ClanInfoResponse?> = _clanInfo

    private val _players = MutableStateFlow<List<ClanPlayersResponse>>(emptyList())
    val players: StateFlow<List<ClanPlayersResponse>> = _players

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _inactivePlayers = MutableStateFlow<List<PlayerActivitySnapshot>>(emptyList())
    val inactivePlayers: StateFlow<List<PlayerActivitySnapshot>> = _inactivePlayers

    @RequiresApi(Build.VERSION_CODES.O)
    fun loadInactivePlayers(clanId: Int) {
        viewModelScope.launch {
            try {
                val snapshots = repository.loadClanSnapshot(clanId)
                val inactive = snapshots.filter { it.inactiveDays >= 7 }
                _inactivePlayers.value = inactive
            } catch (e: Exception) {
                Log.e("ClanDetailViewModel", "Error loading inactive players", e)
                _inactivePlayers.value = emptyList()
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun refreshClan(clanId: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val success = repository.updateClan(clanId)
                if (success) {
                    loadClan(clanId)
                } else {
                    loadClan(clanId)
                }
            } catch (e: Exception) {
                Log.e("ClanDetail", "Error updating clan", e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun loadClan(clanId: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val currentPatch = repository.getCurrentPatch()?.id ?: 83
                val clan = repository.getClanInfo(clanId, currentPatch)
                val playersList = repository.getClanPlayers(clanId)

                _clanInfo.value = clan
                _players.value = playersList

                // Load previous snapshot from local storage (if any)
                val previousSnapshots = repository.loadClanSnapshot(clanId).associateBy { it.brawlhallaId }

                val now = Instant.now().epochSecond // seconds

                val updatedSnapshots = playersList.map { player ->
                    val joinDateSeconds = if (player.joinDate > 1_000_000_000_000) {
                        player.joinDate / 1000
                    } else player.joinDate

                    val previous = previousSnapshots[player.brawlhallaId]

                    if (previous != null) {
                        val xpDiff = player.xp - (previous.xp ?: 0)
                        if (xpDiff > 0) {
                            // Player active → reset inactive days
                            PlayerActivitySnapshot(
                                brawlhallaId = player.brawlhallaId,
                                name = player.name,
                                rank = player.rank,
                                xp = player.xp,
                                joinDate = joinDateSeconds,
                                lastActiveTimestamp = now,
                                inactiveDays = 0,
                                previousXp = player.xp,
                                lastSnapshotTimestamp = now
                            )
                        } else {
                            // Player inactive → accumulate inactive days
                            val daysSinceLastSnapshot = ((now - previous.lastSnapshotTimestamp) / 86400).toInt()
                            PlayerActivitySnapshot(
                                brawlhallaId = player.brawlhallaId,
                                name = player.name,
                                rank = player.rank,
                                xp = player.xp,
                                joinDate = joinDateSeconds,
                                lastActiveTimestamp = previous.lastActiveTimestamp,
                                inactiveDays = previous.inactiveDays + daysSinceLastSnapshot,
                                previousXp = previous.xp,
                                lastSnapshotTimestamp = now
                            )
                        }
                    } else {
                        // New player → baseline snapshot
                        PlayerActivitySnapshot(
                            brawlhallaId = player.brawlhallaId,
                            name = player.name,
                            rank = player.rank,
                            xp = player.xp,
                            joinDate = joinDateSeconds,
                            lastActiveTimestamp = now,
                            inactiveDays = 0,
                            previousXp = player.xp,
                            lastSnapshotTimestamp = now
                        )
                    }
                }



                // Save this updated snapshot for next comparison
                repository.saveClanSnapshot(clanId, updatedSnapshots)

                // Filter inactive players (no XP for >= 7 days)
                val inactive = updatedSnapshots.filter { it.inactiveDays >= 7 }
                _inactivePlayers.value = inactive

            } catch (e: Exception) {
                Log.e("ClanDetailViewModel", "Error loading clan $clanId", e)
                _clanInfo.value = null
                _players.value = emptyList()
                _inactivePlayers.value = emptyList()
            } finally {
                _isLoading.value = false
            }
        }
    }
}
