package com.example.localbusinesspromotionapp.ui.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.localbusinesspromotionapp.data.BusinessRepository
import com.example.localbusinesspromotionapp.data.models.BusinessDashboardData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class BusinessDashboardState {
    object Loading : BusinessDashboardState()
    data class Success(val data: BusinessDashboardData) : BusinessDashboardState()
    data class Error(val message: String) : BusinessDashboardState()
}

class BusinessDashboardViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = BusinessRepository(application)

    private val _dashboardState = MutableStateFlow<BusinessDashboardState>(BusinessDashboardState.Loading)
    val dashboardState: StateFlow<BusinessDashboardState> = _dashboardState.asStateFlow()

    init {
        fetchDashboard()
    }

    fun fetchDashboard() {
        viewModelScope.launch {
            _dashboardState.value = BusinessDashboardState.Loading
            val result = repository.getBusinessDashboard()
            result.onSuccess {
                _dashboardState.value = BusinessDashboardState.Success(it)
            }.onFailure {
                _dashboardState.value = BusinessDashboardState.Error(it.message ?: "Failed to fetch business dashboard")
            }
        }
    }
}
