package com.pixelproof.app.ui.scan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pixelproof.app.domain.model.ScanResult
import com.pixelproof.app.domain.repository.ScanRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ScanUiState(
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class ScanViewModel @Inject constructor(
    private val repository: ScanRepository
) : ViewModel() {

    private val _state = MutableStateFlow(ScanUiState())
    val state: StateFlow<ScanUiState> = _state.asStateFlow()

    // The 3 latest scans for the "Recent" list.
    val recent: StateFlow<List<ScanResult>> = repository.getHistory()
        .map { it.take(3) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // One-time event: "open the result screen for this scan id".
    private val _openResult = Channel<Long>(Channel.BUFFERED)
    val openResult: Flow<Long> = _openResult.receiveAsFlow()

    fun scan(uri: String) {
        if (_state.value.isLoading) return
        viewModelScope.launch {
            _state.value = ScanUiState(isLoading = true)
            val result = repository.scanImage(uri)
            _state.value = ScanUiState(error = result.exceptionOrNull()?.message)
            result.getOrNull()?.let { _openResult.send(it.id) }
        }
    }
}
