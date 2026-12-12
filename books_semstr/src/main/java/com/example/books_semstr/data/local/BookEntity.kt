package com.example.books_semstr.data.local

import androidx.room.Entity

@Entity(tableName = "books", primaryKeys = ["query", "id"])
data class BookEntity(
    val query: String,
    val id: String,
    val title: String,
    val authors: String,
    val firstPublishYear: Int?,
    val coverId: Int?,
    val subjects: String,
    val cachedAt: Long,
)

@Entity(tableName = "favorite_books", primaryKeys = ["id"])
data class FavoriteBookEntity(
    val id: String,
    val title: String,
    val authors: String,
    val firstPublishYear: Int?,
    val coverId: Int?,
    val subjects: String,
    val savedAt: Long,
)
