package com.example.books_semstr.ui.details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.books_semstr.domain.repository.BooksRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class DetailsViewModel(
    private val repository: BooksRepository,
    bookId: String,
) : ViewModel() {
    private val _uiState = MutableStateFlow(DetailsUiState())
    val uiState: StateFlow<DetailsUiState> = _uiState

    init {
        viewModelScope.launch {
            combine(
                repository.observeBook(bookId),
                repository.observeFavoriteIds(),
            ) { book, favoriteIds ->
                book?.copy(isFavorite = book.id in favoriteIds)
            }.collect { book ->
                _uiState.update { DetailsUiState(book = book, isLoading = false) }
            }
        }
    }

    fun toggleFavorite() {
        val book = _uiState.value.book ?: return
        viewModelScope.launch { repository.toggleFavorite(book) }
    }
}
