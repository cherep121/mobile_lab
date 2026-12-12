package com.example.books_semstr.data.repository

import com.example.books_semstr.data.local.BookDao
import com.example.books_semstr.data.local.BookEntity
import com.example.books_semstr.data.local.FavoriteBookEntity
import com.example.books_semstr.data.remote.BookDto
import com.example.books_semstr.data.remote.BooksRemoteDataSource
import com.example.books_semstr.domain.model.Book
import com.example.books_semstr.domain.repository.BooksRepository
import com.example.books_semstr.domain.result.AppResult
import java.io.IOException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class OfflineFirstBooksRepository(
    private val bookDao: BookDao,
    private val remoteDataSource: BooksRemoteDataSource,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : BooksRepository {
    override fun observeBooks(query: String): Flow<List<Book>> =
        bookDao.observeByQuery(query.normalized()).map { entities ->
            entities.map(BookEntity::toDomain)
        }

    override fun observeBook(bookId: String): Flow<Book?> = combine(
        bookDao.observeById(bookId),
        bookDao.observeFavoriteById(bookId),
    ) { cachedBook, favoriteBook ->
        cachedBook?.toDomain() ?: favoriteBook?.toDomain()
    }

    override fun observeFavorites(): Flow<List<Book>> =
        bookDao.observeFavorites().map { entities ->
            entities.map(FavoriteBookEntity::toDomain)
        }

    override fun observeFavoriteIds(): Flow<Set<String>> =
        bookDao.observeFavoriteIds().map(List<String>::toSet)

    override suspend fun toggleFavorite(book: Book) = withContext(ioDispatcher) {
        if (bookDao.isFavorite(book.id)) {
            bookDao.deleteFavorite(book.id)
        } else {
            bookDao.insertFavorite(book.toFavoriteEntity(System.currentTimeMillis()))
        }
    }

    override suspend fun refreshBooks(
        query: String,
        force: Boolean,
        page: Int,
        append: Boolean,
        sort: String?,
    ): AppResult<Unit> =
        withContext(ioDispatcher) {
            val normalizedQuery = query.normalized()
            if (normalizedQuery.isBlank()) return@withContext AppResult.Success(Unit)

            val lastUpdate = bookDao.lastUpdatedAt(normalizedQuery) ?: 0L
            val cacheIsFresh = System.currentTimeMillis() - lastUpdate < CACHE_LIFETIME_MS
            if (!force && page == 1 && !append && cacheIsFresh) {
                return@withContext AppResult.Success(Unit)
            }

            try {
                val now = System.currentTimeMillis()
                val books = remoteDataSource.search(query.trim(), page, sort).map { dto ->
                    dto.toEntity(normalizedQuery, now)
                }
                if (append) {
                    bookDao.insertNew(books)
                } else {
                    bookDao.replaceQuery(normalizedQuery, books)
                }
                AppResult.Success(Unit)
            } catch (error: Exception) {
                val message = if (error is IOException) {
                    "Нет подключения к интернету. Показаны сохранённые данные."
                } else {
                    "Не удалось загрузить книги. Попробуйте ещё раз."
                }
                AppResult.Error(message, error)
            }
        }

    private companion object {
        const val CACHE_LIFETIME_MS = 30 * 60 * 1000L
    }
}

internal fun String.normalized(): String = trim().lowercase()

internal fun BookDto.toEntity(query: String, cachedAt: Long): BookEntity = BookEntity(
    query = query,
    id = key.substringAfterLast('/'),
    title = title,
    authors = authorNames?.joinToString().orEmpty().ifBlank { "Автор не указан" },
    firstPublishYear = firstPublishYear,
    coverId = coverId,
    subjects = subject?.take(5)?.joinToString().orEmpty(),
    cachedAt = cachedAt,
)

internal fun BookEntity.toDomain(): Book = Book(
    id = id,
    title = title,
    authors = authors,
    firstPublishYear = firstPublishYear,
    coverId = coverId,
    subjects = subjects,
)

internal fun FavoriteBookEntity.toDomain(): Book = Book(
    id = id,
    title = title,
    authors = authors,
    firstPublishYear = firstPublishYear,
    coverId = coverId,
    subjects = subjects,
    isFavorite = true,
)

internal fun Book.toFavoriteEntity(savedAt: Long): FavoriteBookEntity = FavoriteBookEntity(
    id = id,
    title = title,
    authors = authors,
    firstPublishYear = firstPublishYear,
    coverId = coverId,
    subjects = subjects,
    savedAt = savedAt,
)
