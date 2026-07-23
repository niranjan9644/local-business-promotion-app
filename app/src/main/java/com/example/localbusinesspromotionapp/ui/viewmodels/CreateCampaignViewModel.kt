package com.example.localbusinesspromotionapp.ui.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.localbusinesspromotionapp.data.BusinessRepository
import com.example.localbusinesspromotionapp.data.models.CreateCampaignRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class CampaignSubmissionState {
    object Idle : CampaignSubmissionState()
    object Loading : CampaignSubmissionState()
    object Success : CampaignSubmissionState()
    data class Error(val message: String) : CampaignSubmissionState()
}

class CreateCampaignViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = BusinessRepository(application)

    private val _submissionState = MutableStateFlow<CampaignSubmissionState>(CampaignSubmissionState.Idle)
    val submissionState: StateFlow<CampaignSubmissionState> = _submissionState.asStateFlow()

    fun createCampaign(request: CreateCampaignRequest) {
        viewModelScope.launch {
            _submissionState.value = CampaignSubmissionState.Loading
            val result = repository.createCampaign(request)
            result.onSuccess {
                _submissionState.value = CampaignSubmissionState.Success
            }.onFailure {
                _submissionState.value = CampaignSubmissionState.Error(it.message ?: "Failed to publish campaign")
            }
        }
    }
    
    fun resetState() {
        _submissionState.value = CampaignSubmissionState.Idle
    }
}
