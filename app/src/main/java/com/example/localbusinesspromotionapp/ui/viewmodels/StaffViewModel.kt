package com.example.localbusinesspromotionapp.ui.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.localbusinesspromotionapp.data.BusinessRepository
import com.example.localbusinesspromotionapp.data.models.StaffMember
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class StaffState {
    object Loading : StaffState()
    data class Success(val staff: List<StaffMember>) : StaffState()
    data class Error(val message: String) : StaffState()
}

class StaffViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = BusinessRepository(application)

    private val _staffState = MutableStateFlow<StaffState>(StaffState.Loading)
    val staffState: StateFlow<StaffState> = _staffState.asStateFlow()

    init {
        fetchStaff()
    }

    fun fetchStaff() {
        viewModelScope.launch {
            _staffState.value = StaffState.Loading
            try {
                repository.getStaffStream().collect { staff ->
                    _staffState.value = StaffState.Success(staff)
                }
            } catch (e: Exception) {
                _staffState.value = StaffState.Error(e.message ?: "Failed to fetch staff")
            }
        }
    }
}
