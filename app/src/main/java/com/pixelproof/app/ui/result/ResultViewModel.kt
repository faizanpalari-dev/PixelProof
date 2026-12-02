package com.pixelproof.app.ui.result

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pixelproof.app.domain.model.ScanResult
import com.pixelproof.app.domain.repository.ScanRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ResultViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    repository: ScanRepository
) : ViewModel() {

    // "id" comes from the navigation route: result/{id}
    private val scanId: Long = savedStateHandle["id"] ?: -1L

    private val _result = MutableStateFlow<ScanResult?>(null)
    val result: StateFlow<ScanResult?> = _result.asStateFlow()

    init {
        viewModelScope.launch { _result.value = repository.getScan(scanId) }
    }
}
