package com.example.books_semstr.ui.search

import com.example.books_semstr.domain.model.Book

data class SearchUiState(
    val query: String = "",
    val books: List<Book> = emptyList(),
    val isLoading: Boolean = true,
    val isLoadingMore: Boolean = false,
    val errorMessage: String? = null,
)

sealed interface SearchEvent {
    data class Search(val query: String) : SearchEvent
    data class ToggleFavorite(val book: Book) : SearchEvent
    data object GoHome : SearchEvent
    data object LoadMore : SearchEvent
    data object Retry : SearchEvent
}
