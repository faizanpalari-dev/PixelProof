package com.pixelproof.app.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pixelproof.app.domain.model.ScanResult
import com.pixelproof.app.domain.model.Verdict
import com.pixelproof.app.domain.repository.ScanRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class HistoryViewModel @Inject constructor(
    repository: ScanRepository
) : ViewModel() {

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    // null means "All"
    private val _filter = MutableStateFlow<Verdict?>(null)
    val filter: StateFlow<Verdict?> = _filter.asStateFlow()

    // History list after search and filter are applied.
    val items: StateFlow<List<ScanResult>> = combine(
        repository.getHistory(), _query, _filter
    ) { list, query, filter ->
        list.filter { scan ->
            (filter == null || scan.verdict == filter) &&
                scan.fileName.contains(query, ignoreCase = true)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun onQueryChange(text: String) { _query.value = text }
    fun onFilterChange(verdict: Verdict?) { _filter.value = verdict }
}
