package com.example.books_semstr

import android.content.Context
import androidx.room.Room
import com.example.books_semstr.data.local.BooksDatabase
import com.example.books_semstr.data.remote.BooksRemoteDataSource
import com.example.books_semstr.data.remote.OpenLibraryApi
import com.example.books_semstr.data.repository.OfflineFirstBooksRepository
import com.example.books_semstr.domain.repository.BooksRepository
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class AppContainer(context: Context) {
    private val database = Room.databaseBuilder(
        context,
        BooksDatabase::class.java,
        "books.db",
    ).build()

    private val api = Retrofit.Builder()
        .baseUrl("https://openlibrary.org/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(OpenLibraryApi::class.java)

    val booksRepository: BooksRepository = OfflineFirstBooksRepository(
        bookDao = database.bookDao(),
        remoteDataSource = BooksRemoteDataSource(api),
    )
}
