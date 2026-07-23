package com.example.localbusinesspromotionapp.ui.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.localbusinesspromotionapp.data.BusinessRepository
import com.example.localbusinesspromotionapp.data.models.BillingData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class BillingState {
    object Loading : BillingState()
    data class Success(val data: BillingData) : BillingState()
    data class Error(val message: String) : BillingState()
}

class BillingViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = BusinessRepository(application)

    private val _billingState = MutableStateFlow<BillingState>(BillingState.Loading)
    val billingState: StateFlow<BillingState> = _billingState.asStateFlow()

    init {
        fetchBilling()
    }

    fun fetchBilling() {
        viewModelScope.launch {
            _billingState.value = BillingState.Loading
            val result = repository.getBillingData()
            result.onSuccess {
                _billingState.value = BillingState.Success(it)
            }.onFailure {
                _billingState.value = BillingState.Error(it.message ?: "Failed to fetch billing info")
            }
        }
    }
}
