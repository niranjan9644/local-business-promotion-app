package com.example.localbusinesspromotionapp.ui.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.localbusinesspromotionapp.data.HomeRepository
import com.example.localbusinesspromotionapp.data.models.HomeFeedResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class HomeFeedState {
    object Loading : HomeFeedState()
    data class Success(val data: HomeFeedResponse) : HomeFeedState()
    data class Error(val message: String) : HomeFeedState()
}

class CustomerHomeViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = HomeRepository()

    private val _feedState = MutableStateFlow<HomeFeedState>(HomeFeedState.Loading)
    val feedState: StateFlow<HomeFeedState> = _feedState.asStateFlow()

    init {
        fetchHomeFeed()
    }

    fun fetchHomeFeed() {
        viewModelScope.launch {
            _feedState.value = HomeFeedState.Loading
            try {
                repository.getHomeFeedStream().collect { feedResponse ->
                    _feedState.value = HomeFeedState.Success(feedResponse)
                }
            } catch (e: Exception) {
                _feedState.value = HomeFeedState.Error(e.message ?: "Failed to load home feed")
            }
        }
    }
}
