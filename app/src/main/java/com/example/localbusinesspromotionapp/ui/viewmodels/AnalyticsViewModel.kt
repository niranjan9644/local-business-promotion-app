package com.example.localbusinesspromotionapp.ui.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.localbusinesspromotionapp.data.BusinessRepository
import com.example.localbusinesspromotionapp.data.models.AnalyticsData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class AnalyticsState {
    object Loading : AnalyticsState()
    data class Success(val data: AnalyticsData) : AnalyticsState()
    data class Error(val message: String) : AnalyticsState()
}

class AnalyticsViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = BusinessRepository(application)

    private val _analyticsState = MutableStateFlow<AnalyticsState>(AnalyticsState.Loading)
    val analyticsState: StateFlow<AnalyticsState> = _analyticsState.asStateFlow()

    init {
        fetchAnalytics()
    }

    fun fetchAnalytics() {
        viewModelScope.launch {
            _analyticsState.value = AnalyticsState.Loading
            val result = repository.getAnalytics()
            result.onSuccess {
                _analyticsState.value = AnalyticsState.Success(it)
            }.onFailure {
                _analyticsState.value = AnalyticsState.Error(it.message ?: "Failed to fetch analytics")
            }
        }
    }
}
