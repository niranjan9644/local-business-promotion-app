package com.example.localbusinesspromotionapp.ui.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.localbusinesspromotionapp.data.BusinessRepository
import com.example.localbusinesspromotionapp.data.models.BookingData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class BookingState {
    object Loading : BookingState()
    data class Success(val bookings: List<BookingData>) : BookingState()
    data class Error(val message: String) : BookingState()
}

class BookingViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = BusinessRepository(application)

    private val _bookingsState = MutableStateFlow<BookingState>(BookingState.Loading)
    val bookingsState: StateFlow<BookingState> = _bookingsState.asStateFlow()

    init {
        fetchBookings()
    }

    fun fetchBookings() {
        viewModelScope.launch {
            _bookingsState.value = BookingState.Loading
            try {
                repository.getBookingsStream().collect { bookings ->
                    _bookingsState.value = BookingState.Success(bookings)
                }
            } catch (e: Exception) {
                _bookingsState.value = BookingState.Error(e.message ?: "Failed to fetch bookings")
            }
        }
    }

    fun acceptBooking(id: String) {
        viewModelScope.launch {
            val result = repository.acceptBooking(id)
            result.onSuccess {
                // Update local state to show booking as accepted
                val currentState = _bookingsState.value
                if (currentState is BookingState.Success) {
                    val updatedList = currentState.bookings.map {
                        if (it.id == id) it.copy(status = "Accepted") else it
                    }
                    _bookingsState.value = BookingState.Success(updatedList)
                }
            }
        }
    }
}
