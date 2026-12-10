package com.example.localbusinesspromotionapp.ui.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.localbusinesspromotionapp.data.SavedRepository
import com.example.localbusinesspromotionapp.data.models.SavedItemModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class SavedState {
    object Loading : SavedState()
    data class Success(val savedPlaces: List<SavedItemModel>) : SavedState()
    data class Error(val message: String) : SavedState()
}

class SavedViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = SavedRepository()

    private val _savedState = MutableStateFlow<SavedState>(SavedState.Loading)
    val savedState: StateFlow<SavedState> = _savedState.asStateFlow()

    init {
        fetchSavedPlaces()
    }

    fun fetchSavedPlaces() {
        viewModelScope.launch {
            _savedState.value = SavedState.Loading
            val result = repository.getSavedItems(getApplication())
            result.onSuccess {
                _savedState.value = SavedState.Success(it)
            }.onFailure {
                _savedState.value = SavedState.Error(it.message ?: "Failed to fetch saved places")
            }
        }
    }
}
