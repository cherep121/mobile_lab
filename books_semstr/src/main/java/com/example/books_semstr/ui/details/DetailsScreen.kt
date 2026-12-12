package com.example.books_semstr.ui.details

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.example.books_semstr.domain.model.Book

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailsScreen(
    viewModel: DetailsViewModel,
    onBack: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("О книге") },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.semantics { contentDescription = "Назад" },
                    ) {
                        Text(text = "←", fontSize = 30.sp)
                    }
                },
            )
        },
    ) { padding ->
        when {
            uiState.isLoading -> Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center,
            ) { CircularProgressIndicator() }
            uiState.book == null -> Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center,
            ) { Text("Информация о книге не найдена") }
            else -> BookDetails(
                book = checkNotNull(uiState.book),
                modifier = Modifier.padding(padding),
                onToggleFavorite = viewModel::toggleFavorite,
            )
        }
    }
}

@Composable
private fun BookDetails(
    book: Book,
    modifier: Modifier = Modifier,
    onToggleFavorite: () -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top,
    ) {
        var imageFailed by remember(book.coverUrl) { mutableStateOf(false) }
        if (book.coverUrl != null && !imageFailed) {
            AsyncImage(
                model = book.coverUrl,
                contentDescription = "Обложка книги ${book.title}",
                modifier = Modifier
                    .size(width = 190.dp, height = 270.dp)
                    .clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop,
                onError = { imageFailed = true },
            )
        } else {
            Box(
                modifier = Modifier.size(width = 190.dp, height = 270.dp),
                contentAlignment = Alignment.Center,
            ) { Text("Обложка отсутствует", textAlign = TextAlign.Center) }
        }

        Spacer(Modifier.height(20.dp))
        Text(
            text = book.title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        Text(book.authors, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(12.dp))
        Button(onClick = onToggleFavorite) {
            Text(if (book.isFavorite) "♥ Убрать из избранного" else "♡ Добавить в избранное")
        }
        book.firstPublishYear?.let { year ->
            Spacer(Modifier.height(8.dp))
            Text("Год первой публикации: $year")
        }
        if (book.subjects.isNotBlank()) {
            Spacer(Modifier.height(20.dp))
            Text(
                text = "Темы",
                modifier = Modifier.fillMaxWidth(),
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(6.dp))
            Text(book.subjects, modifier = Modifier.fillMaxWidth())
        }
    }
}
