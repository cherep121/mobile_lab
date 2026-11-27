package com.example.books_semstr.ui.details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.books_semstr.domain.repository.BooksRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class DetailsViewModel(
    repository: BooksRepository,
    bookId: String,
) : ViewModel() {
    private val _uiState = MutableStateFlow(DetailsUiState())
    val uiState: StateFlow<DetailsUiState> = _uiState

    init {
        viewModelScope.launch {
            repository.observeBook(bookId).collect { book ->
                _uiState.update { DetailsUiState(book = book, isLoading = false) }
            }
        }
    }
}
