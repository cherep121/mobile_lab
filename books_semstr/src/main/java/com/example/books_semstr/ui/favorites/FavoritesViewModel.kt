package com.example.books_semstr.ui.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.books_semstr.domain.model.Book
import com.example.books_semstr.domain.repository.BooksRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FavoritesViewModel(
    private val repository: BooksRepository,
) : ViewModel() {
    val books: StateFlow<List<Book>> = repository.observeFavorites().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    fun removeFromFavorites(book: Book) {
        viewModelScope.launch { repository.toggleFavorite(book) }
    }
}
