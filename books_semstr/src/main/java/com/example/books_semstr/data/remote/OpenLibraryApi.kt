package com.example.books_semstr.data.remote

import com.google.gson.annotations.SerializedName
import retrofit2.http.GET
import retrofit2.http.Query

interface OpenLibraryApi {
    @GET("search.json")
    suspend fun searchBooks(
        @Query("q") query: String,
        @Query("fields") fields: String = SEARCH_FIELDS,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 15,
        @Query("sort") sort: String? = null,
        @Query("lang") language: String = "ru",
    ): SearchResponse

    companion object {
        const val SEARCH_FIELDS = "key,title,author_name,first_publish_year,cover_i,subject"
    }
}

data class SearchResponse(
    val docs: List<BookDto> = emptyList(),
)

data class BookDto(
    val key: String,
    val title: String,
    @SerializedName("author_name") val authorNames: List<String>? = null,
    @SerializedName("first_publish_year") val firstPublishYear: Int? = null,
    @SerializedName("cover_i") val coverId: Int? = null,
    val subject: List<String>? = null,
)
