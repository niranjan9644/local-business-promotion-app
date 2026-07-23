package com.example.localbusinesspromotionapp.ui.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.localbusinesspromotionapp.data.DealsRepository
import com.example.localbusinesspromotionapp.data.models.DealDetails
import com.example.localbusinesspromotionapp.data.models.DealItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class DealsState {
    object Loading : DealsState()
    data class Success(val deals: List<DealItem>) : DealsState()
    data class Error(val message: String) : DealsState()
}

sealed class DealDetailsState {
    object Loading : DealDetailsState()
    data class Success(val details: DealDetails) : DealDetailsState()
    data class Error(val message: String) : DealDetailsState()
}

class DealsViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = DealsRepository()

    private val _dealsState = MutableStateFlow<DealsState>(DealsState.Loading)
    val dealsState: StateFlow<DealsState> = _dealsState.asStateFlow()

    private val _dealDetailsState = MutableStateFlow<DealDetailsState>(DealDetailsState.Loading)
    val dealDetailsState: StateFlow<DealDetailsState> = _dealDetailsState.asStateFlow()

    init {
        fetchDeals()
    }

    fun fetchDeals() {
        viewModelScope.launch {
            _dealsState.value = DealsState.Loading
            val result = repository.getDeals()
            result.onSuccess {
                _dealsState.value = DealsState.Success(it)
            }.onFailure {
                _dealsState.value = DealsState.Error(it.message ?: "Failed to fetch deals")
            }
        }
    }

    fun fetchDealDetails() {
        viewModelScope.launch {
            _dealDetailsState.value = DealDetailsState.Loading
            val result = repository.getDealDetails()
            result.onSuccess {
                _dealDetailsState.value = DealDetailsState.Success(it)
            }.onFailure {
                _dealDetailsState.value = DealDetailsState.Error(it.message ?: "Failed to fetch deal details")
            }
        }
    }
}
