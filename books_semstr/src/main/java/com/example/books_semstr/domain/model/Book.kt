package com.example.books_semstr.domain.model

data class Book(
    val id: String,
    val title: String,
    val authors: String,
    val firstPublishYear: Int?,
    val coverId: Int?,
    val subjects: String,
    val isFavorite: Boolean = false,
) {
    val coverUrl: String?
        get() = coverId?.let { "https://covers.openlibrary.org/b/id/$it-M.jpg" }
}
