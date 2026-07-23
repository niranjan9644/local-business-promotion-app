package com.example.localbusinesspromotionapp.ui.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.localbusinesspromotionapp.data.BusinessRepository
import com.example.localbusinesspromotionapp.data.models.CustomerData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

sealed class CustomerDatabaseState {
    object Loading : CustomerDatabaseState()
    data class Success(val customers: List<CustomerData>) : CustomerDatabaseState()
    data class Error(val message: String) : CustomerDatabaseState()
}

class CustomerDatabaseViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = BusinessRepository(application)

    private val _customersState = MutableStateFlow<CustomerDatabaseState>(CustomerDatabaseState.Loading)
    val customersState: StateFlow<CustomerDatabaseState> = _customersState.asStateFlow()

    init {
        observeCustomers()
        refreshCustomers()
    }

    private fun observeCustomers() {
        viewModelScope.launch {
            repository.getCustomersStream().collectLatest { customers ->
                _customersState.value = CustomerDatabaseState.Success(customers)
            }
        }
    }

    fun refreshCustomers() {
        viewModelScope.launch {
            _customersState.value = CustomerDatabaseState.Loading
            repository.refreshCustomers()
        }
    }
}
