package com.example.brawlhub.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.brawlhub.backendconnection.Repository
import com.example.brawlhub.backendconnection.backendmodels.NewsItem
import com.example.brawlhub.backendconnection.backendmodels.PatchResponse
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class HomeViewModel(
    private val repository: Repository
) : ViewModel() {

    private val _news = MutableStateFlow<List<NewsItem>>(emptyList())
    val news: StateFlow<List<NewsItem>> = _news

    private val _patch = MutableStateFlow<PatchResponse?>(null)
    val patch: StateFlow<PatchResponse?> = _patch

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    init {
        fetchHomeData()
    }

    private fun fetchHomeData() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val newsDeferred = async { repository.getLatestNews() }
                val patchDeferred = async { repository.getCurrentPatch() }


                val newsList = newsDeferred.await()
                println("Fetched ${newsList.size} news items: ${newsList.firstOrNull()}")
                _news.value = newsList


                _news.value = newsDeferred.await()
                _patch.value = patchDeferred.await()
            } catch (e: Exception) {
                _error.value = e.localizedMessage ?: "Unknown error"
            } finally {
                _isLoading.value = false
            }
        }
    }
}
