package com.example.books_semstr.ui.details

import com.example.books_semstr.domain.model.Book

data class DetailsUiState(
    val book: Book? = null,
    val isLoading: Boolean = true,
)
