package com.example.localbusinesspromotionapp.ui.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.localbusinesspromotionapp.data.BusinessRepository
import com.example.localbusinesspromotionapp.data.models.AddInventoryItemRequest
import com.example.localbusinesspromotionapp.data.models.InventoryItemData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

sealed class InventoryState {
    object Loading : InventoryState()
    data class Success(val items: List<InventoryItemData>) : InventoryState()
    data class Error(val message: String) : InventoryState()
}

class InventoryViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = BusinessRepository(application)

    private val _inventoryState = MutableStateFlow<InventoryState>(InventoryState.Loading)
    val inventoryState: StateFlow<InventoryState> = _inventoryState.asStateFlow()

    private val _isAddingItem = MutableStateFlow(false)
    val isAddingItem: StateFlow<Boolean> = _isAddingItem.asStateFlow()

    init {
        observeInventory()
        refreshInventory()
    }

    private fun observeInventory() {
        viewModelScope.launch {
            repository.getInventoryStream().collectLatest { items ->
                _inventoryState.value = InventoryState.Success(items)
            }
        }
    }

    fun refreshInventory() {
        viewModelScope.launch {
            _inventoryState.value = InventoryState.Loading
            repository.refreshInventory()
        }
    }

    fun addInventoryItem(name: String, quantity: String, status: String) {
        viewModelScope.launch {
            _isAddingItem.value = true
            val request = AddInventoryItemRequest(name, quantity, status)
            repository.addInventoryItem(request)
            // The Room Flow will automatically emit the new item and update UI!
            _isAddingItem.value = false
        }
    }
}
