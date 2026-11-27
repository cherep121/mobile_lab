package com.example.books_semstr.data.remote

class BooksRemoteDataSource(private val api: OpenLibraryApi) {
    suspend fun search(query: String): List<BookDto> = api.searchBooks(query).docs
}
