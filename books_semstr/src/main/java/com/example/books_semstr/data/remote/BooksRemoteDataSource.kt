package com.example.books_semstr.data.remote

class BooksRemoteDataSource(private val api: OpenLibraryApi) {
    suspend fun search(query: String, page: Int, sort: String?): List<BookDto> =
        api.searchBooks(query = query, page = page, sort = sort).docs
}
