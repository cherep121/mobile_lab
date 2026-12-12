package com.example.books_semstr

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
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
    )
        .addMigrations(MIGRATION_1_2)
        .build()

    private val api = Retrofit.Builder()
        .baseUrl("https://openlibrary.org/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(OpenLibraryApi::class.java)

    val booksRepository: BooksRepository = OfflineFirstBooksRepository(
        bookDao = database.bookDao(),
        remoteDataSource = BooksRemoteDataSource(api),
    )

    private companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS favorite_books (
                        id TEXT NOT NULL PRIMARY KEY,
                        title TEXT NOT NULL,
                        authors TEXT NOT NULL,
                        firstPublishYear INTEGER,
                        coverId INTEGER,
                        subjects TEXT NOT NULL,
                        savedAt INTEGER NOT NULL
                    )
                    """.trimIndent(),
                )
            }
        }
    }
}
