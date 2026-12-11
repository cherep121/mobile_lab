package com.example.books_semstr.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface BookDao {
    @Query("SELECT * FROM books WHERE query = :query ORDER BY cachedAt, title COLLATE NOCASE")
    fun observeByQuery(query: String): Flow<List<BookEntity>>

    @Query("SELECT * FROM books WHERE id = :id LIMIT 1")
    fun observeById(id: String): Flow<BookEntity?>

    @Query("SELECT MAX(cachedAt) FROM books WHERE query = :query")
    suspend fun lastUpdatedAt(query: String): Long?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(books: List<BookEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertNew(books: List<BookEntity>)

    @Query("DELETE FROM books WHERE query = :query")
    suspend fun deleteByQuery(query: String)

    @Transaction
    suspend fun replaceQuery(query: String, books: List<BookEntity>) {
        deleteByQuery(query)
        insertAll(books)
    }
}
