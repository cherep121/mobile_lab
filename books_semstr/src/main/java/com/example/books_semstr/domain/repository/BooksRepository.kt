package com.example.books_semstr.domain.repository

import com.example.books_semstr.domain.model.Book
import com.example.books_semstr.domain.result.AppResult
import kotlinx.coroutines.flow.Flow

interface BooksRepository {
    fun observeBooks(query: String): Flow<List<Book>>
    fun observeBook(bookId: String): Flow<Book?>
    suspend fun refreshBooks(query: String, force: Boolean = false): AppResult<Unit>
}
