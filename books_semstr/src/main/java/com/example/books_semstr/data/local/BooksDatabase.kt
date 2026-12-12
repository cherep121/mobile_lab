package com.example.books_semstr.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [BookEntity::class, FavoriteBookEntity::class],
    version = 2,
    exportSchema = false,
)
abstract class BooksDatabase : RoomDatabase() {
    abstract fun bookDao(): BookDao
}
