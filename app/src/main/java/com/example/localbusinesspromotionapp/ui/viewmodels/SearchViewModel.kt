package com.example.localbusinesspromotionapp.ui.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.localbusinesspromotionapp.data.SearchRepository
import com.example.localbusinesspromotionapp.data.models.SearchResultItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class SearchState {
    object Idle : SearchState()
    object Loading : SearchState()
    data class Success(val results: List<SearchResultItem>) : SearchState()
    data class Error(val message: String) : SearchState()
}

class SearchViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = SearchRepository()

    private val _searchState = MutableStateFlow<SearchState>(SearchState.Idle)
    val searchState: StateFlow<SearchState> = _searchState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    init {
        // Perform an initial search
        updateQuery("coffee near me")
        performSearch()
    }

    fun updateQuery(query: String) {
        _searchQuery.value = query
    }

    fun performSearch() {
        if (_searchQuery.value.isBlank()) {
            _searchState.value = SearchState.Idle
            return
        }
        
        viewModelScope.launch {
            _searchState.value = SearchState.Loading
            val result = repository.searchBusinesses(_searchQuery.value)
            result.onSuccess {
                _searchState.value = SearchState.Success(it)
            }.onFailure {
                _searchState.value = SearchState.Error(it.message ?: "Search failed")
            }
        }
    }
}
