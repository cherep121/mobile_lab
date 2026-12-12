package com.example.books_semstr.ui.search

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.example.books_semstr.domain.model.Book

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    viewModel: SearchViewModel,
    onOpenBook: (String) -> Unit,
    onOpenFavorites: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var searchText by rememberSaveable { mutableStateOf(uiState.query) }
    val keyboardController = LocalSoftwareKeyboardController.current

    fun submitSearch() {
        viewModel.onEvent(SearchEvent.Search(searchText))
        keyboardController?.hide()
    }

    fun returnHome() {
        searchText = ""
        viewModel.onEvent(SearchEvent.GoHome)
    }

    BackHandler(enabled = uiState.query.isNotBlank()) { returnHome() }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Каталог книг") },
                navigationIcon = {
                    if (uiState.query.isNotBlank()) {
                        IconButton(
                            onClick = { returnHome() },
                            modifier = Modifier.semantics {
                                contentDescription = "Вернуться на главную"
                            },
                        ) { Text("←", fontSize = 30.sp) }
                    }
                },
                actions = {
                    TextButton(onClick = onOpenFavorites) { Text("Избранное") }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = searchText,
                    onValueChange = { searchText = it },
                    modifier = Modifier.weight(1f),
                    label = { Text("Название или автор") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { submitSearch() }),
                )
                Button(onClick = { submitSearch() }, enabled = searchText.isNotBlank()) {
                    Text("Найти")
                }
            }

            if (uiState.isLoading) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            Spacer(Modifier.height(12.dp))
            when {
                uiState.books.isNotEmpty() -> BookList(
                    books = uiState.books,
                    isLoadingMore = uiState.isLoadingMore,
                    onLoadMore = { viewModel.onEvent(SearchEvent.LoadMore) },
                    onOpenBook = onOpenBook,
                    onToggleFavorite = {
                        viewModel.onEvent(SearchEvent.ToggleFavorite(it))
                    },
                )
                uiState.isLoading -> Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) { Text("Загрузка книг...") }
                uiState.errorMessage != null -> ErrorContent(
                    onRetry = { viewModel.onEvent(SearchEvent.Retry) },
                )
                else -> Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) { Text("Книги не найдены") }
            }
        }
    }
}

@Composable
private fun BookList(
    books: List<Book>,
    isLoadingMore: Boolean,
    onLoadMore: () -> Unit,
    onOpenBook: (String) -> Unit,
    onToggleFavorite: (Book) -> Unit,
) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items(books, key = { it.id }) { book ->
            BookCard(
                book = book,
                onClick = { onOpenBook(book.id) },
                onToggleFavorite = { onToggleFavorite(book) },
            )
        }
        item {
            Button(
                onClick = onLoadMore,
                enabled = !isLoadingMore,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
            ) {
                Text(if (isLoadingMore) "Загрузка..." else "Показать ещё")
            }
        }
    }
}

@Composable
fun BookCard(
    book: Book,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            var imageFailed by remember(book.coverUrl) { mutableStateOf(false) }
            if (book.coverUrl != null && !imageFailed) {
                AsyncImage(
                    model = book.coverUrl,
                    contentDescription = "Обложка книги ${book.title}",
                    modifier = Modifier
                        .size(width = 80.dp, height = 112.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop,
                    onError = { imageFailed = true },
                )
            } else {
                Box(
                    modifier = Modifier.size(width = 80.dp, height = 112.dp),
                    contentAlignment = Alignment.Center,
                ) { Text("Нет\nобложки") }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(book.title, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Text(book.authors, style = MaterialTheme.typography.bodyMedium)
                book.firstPublishYear?.let { year ->
                    Text("Первая публикация: $year")
                }
            }
            IconButton(onClick = onToggleFavorite) {
                Text(
                    text = if (book.isFavorite) "♥" else "♡",
                    fontSize = 26.sp,
                    color = if (book.isFavorite) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun ErrorContent(onRetry: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text("Не удалось получить данные")
        Spacer(Modifier.height(8.dp))
        Button(onClick = onRetry) { Text("Повторить") }
    }
}
