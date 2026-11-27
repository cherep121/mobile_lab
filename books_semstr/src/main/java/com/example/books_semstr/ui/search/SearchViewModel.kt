package com.example.books_semstr.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.books_semstr.domain.repository.BooksRepository
import com.example.books_semstr.domain.result.AppResult
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModel(private val repository: BooksRepository) : ViewModel() {
    private val query = MutableStateFlow(DEFAULT_QUERY)
    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState

    init {
        viewModelScope.launch {
            query.flatMapLatest(repository::observeBooks).collect { books ->
                _uiState.update { it.copy(query = query.value, books = books) }
            }
        }
        refresh(force = false)
    }

    fun onEvent(event: SearchEvent) {
        when (event) {
            is SearchEvent.Search -> {
                val newQuery = event.query.trim()
                if (newQuery.isBlank()) return
                query.value = newQuery
                _uiState.update {
                    it.copy(query = newQuery, books = emptyList(), errorMessage = null)
                }
                refresh(force = true)
            }
            SearchEvent.Retry -> refresh(force = true)
        }
    }

    private fun refresh(force: Boolean) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = repository.refreshBooks(query.value, force)) {
                is AppResult.Success -> _uiState.update { it.copy(isLoading = false) }
                is AppResult.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
            }
        }
    }

    companion object {
        const val DEFAULT_QUERY = "android programming"
    }
}
