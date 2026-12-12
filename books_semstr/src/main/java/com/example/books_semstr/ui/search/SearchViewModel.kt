package com.example.books_semstr.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.books_semstr.domain.repository.BooksRepository
import com.example.books_semstr.domain.result.AppResult
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModel(private val repository: BooksRepository) : ViewModel() {
    private val query = MutableStateFlow(HOME_QUERY)
    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState
    private var currentPage = 1

    init {
        viewModelScope.launch {
            query.flatMapLatest { currentQuery ->
                combine(
                    repository.observeBooks(currentQuery),
                    repository.observeFavoriteIds(),
                ) { books, favoriteIds ->
                    books.map { book -> book.copy(isFavorite = book.id in favoriteIds) }
                }
            }.collect { books ->
                _uiState.update { it.copy(books = books) }
            }
        }
        refresh(force = false, page = 1, append = false)
    }

    fun onEvent(event: SearchEvent) {
        when (event) {
            is SearchEvent.Search -> {
                val newQuery = event.query.trim()
                if (newQuery.isBlank()) return
                currentPage = 1
                query.value = newQuery
                _uiState.update { it.copy(query = newQuery, errorMessage = null) }
                refresh(force = true, page = 1, append = false)
            }
            is SearchEvent.ToggleFavorite -> viewModelScope.launch {
                repository.toggleFavorite(event.book)
            }
            SearchEvent.GoHome -> {
                currentPage = 1
                query.value = HOME_QUERY
                _uiState.update { it.copy(query = "", errorMessage = null) }
                refresh(force = false, page = 1, append = false)
            }
            SearchEvent.LoadMore -> loadMore()
            SearchEvent.Retry -> refresh(force = true, page = 1, append = false)
        }
    }

    private fun loadMore() {
        if (_uiState.value.isLoading || _uiState.value.isLoadingMore) return
        refresh(force = true, page = currentPage + 1, append = true)
    }

    private fun refresh(force: Boolean, page: Int, append: Boolean) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = !append,
                    isLoadingMore = append,
                    errorMessage = null,
                )
            }
            val sort = if (query.value == HOME_QUERY) RANDOM_SORT else null
            when (
                val result = repository.refreshBooks(
                    query = query.value,
                    force = force,
                    page = page,
                    append = append,
                    sort = sort,
                )
            ) {
                is AppResult.Success -> {
                    currentPage = page
                    _uiState.update { it.copy(isLoading = false, isLoadingMore = false) }
                }
                is AppResult.Error -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        isLoadingMore = false,
                        errorMessage = result.message,
                    )
                }
            }
        }
    }

    companion object {
        const val HOME_QUERY = "language:rus cover_i:*"
        const val RANDOM_SORT = "random"
    }
}
