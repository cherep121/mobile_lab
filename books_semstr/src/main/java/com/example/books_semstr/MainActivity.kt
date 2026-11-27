package com.example.books_semstr

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.books_semstr.domain.repository.BooksRepository
import com.example.books_semstr.ui.search.SearchScreen
import com.example.books_semstr.ui.search.SearchViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repository = (application as BooksApplication).container.booksRepository

        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val searchViewModel: SearchViewModel = viewModel(
                        factory = searchViewModelFactory(repository),
                    )
                    SearchScreen(
                        viewModel = searchViewModel,
                        onOpenBook = {},
                    )
                }
            }
        }
    }
}

private fun searchViewModelFactory(repository: BooksRepository) =
    object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            SearchViewModel(repository) as T
    }
