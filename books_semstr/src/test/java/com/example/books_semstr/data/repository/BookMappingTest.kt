package com.example.books_semstr.data.repository

import com.example.books_semstr.data.remote.BookDto
import com.example.books_semstr.domain.model.Book
import org.junit.Assert.assertEquals
import org.junit.Test

class BookMappingTest {
    @Test
    fun dtoIsMappedToCachedEntity() {
        val dto = BookDto(
            key = "/works/OL123W",
            title = "Тестовая книга",
            authorNames = listOf("Первый автор", "Второй автор"),
            firstPublishYear = 2020,
            coverId = 42,
            subject = listOf("Android", "Kotlin"),
        )

        val entity = dto.toEntity(query = "kotlin", cachedAt = 100L)

        assertEquals("OL123W", entity.id)
        assertEquals("Первый автор, Второй автор", entity.authors)
        assertEquals("Android, Kotlin", entity.subjects)
        assertEquals(100L, entity.cachedAt)
    }

    @Test
    fun missingAuthorGetsReadableText() {
        val dto = BookDto(key = "OL1W", title = "Без автора")

        val entity = dto.toEntity(query = "test", cachedAt = 0L)

        assertEquals("Автор не указан", entity.authors)
    }

    @Test
    fun favoriteKeepsBookDataForOfflineUse() {
        val book = Book(
            id = "OL42W",
            title = "Избранная книга",
            authors = "Автор",
            firstPublishYear = 2024,
            coverId = 123,
            subjects = "Тема",
        )

        val favorite = book.toFavoriteEntity(savedAt = 500L)
        val restored = favorite.toDomain()

        assertEquals(book.id, restored.id)
        assertEquals(book.title, restored.title)
        assertEquals(book.coverId, restored.coverId)
        assertEquals(true, restored.isFavorite)
    }
}
