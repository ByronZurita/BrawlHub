package com.example.brawlhub.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.brawlhub.backendconnection.Repository
import com.example.brawlhub.backendconnection.backendmodels.ClanSearchResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ClanViewModel(private val repository: Repository) : ViewModel() {

    private val _clans = MutableStateFlow<List<ClanSearchResult>>(emptyList())
    val clans: StateFlow<List<ClanSearchResult>> = _clans

    private val _topClans = MutableStateFlow<List<ClanSearchResult>>(emptyList())
    val topClans: StateFlow<List<ClanSearchResult>> = _topClans

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    // Bookmarked clans stored as full objects in Repository
    val bookmarkedClans: StateFlow<List<ClanSearchResult>> = repository.bookmarkedClans

    init {
        viewModelScope.launch {
            loadTopClans()
            repository.loadBookmarkedClans()
        }
    }

    fun searchClan(name: String) {
        if (name.isBlank()) return
        _isLoading.value = true
        _error.value = null

        viewModelScope.launch {
            try {
                _clans.value = repository.searchClan(name)
                repository.loadBookmarkedClans()
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun loadTopClans() {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                _topClans.value = repository.getTopClans()
                repository.loadBookmarkedClans()
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }


    fun toggleBookmark(clan: ClanSearchResult) {
        viewModelScope.launch {
            if (isBookmarked(clan.clanId)) {
                repository.removeBookmark(clan.clanId) // Int
            } else {
                repository.addBookmark(clan)
            }
        }
    }


    fun isBookmarked(clanId: Int): Boolean {
        return bookmarkedClans.value.any { it.clanId == clanId }
    }
}
