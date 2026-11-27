package com.example.books_semstr.ui.search

import com.example.books_semstr.domain.model.Book

data class SearchUiState(
    val query: String = SearchViewModel.DEFAULT_QUERY,
    val books: List<Book> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
)

sealed interface SearchEvent {
    data class Search(val query: String) : SearchEvent
    data object Retry : SearchEvent
}
