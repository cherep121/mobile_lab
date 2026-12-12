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
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.books_semstr.domain.repository.BooksRepository
import com.example.books_semstr.ui.details.DetailsScreen
import com.example.books_semstr.ui.details.DetailsViewModel
import com.example.books_semstr.ui.navigation.DetailsRoute
import com.example.books_semstr.ui.navigation.FavoritesRoute
import com.example.books_semstr.ui.navigation.SearchRoute
import com.example.books_semstr.ui.favorites.FavoritesScreen
import com.example.books_semstr.ui.favorites.FavoritesViewModel
import com.example.books_semstr.ui.search.SearchScreen
import com.example.books_semstr.ui.search.SearchViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repository = (application as BooksApplication).container.booksRepository

        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val navController = rememberNavController()
                    NavHost(navController = navController, startDestination = SearchRoute) {
                        composable<SearchRoute> {
                            val searchViewModel: SearchViewModel = viewModel(
                                factory = searchViewModelFactory(repository),
                            )
                            SearchScreen(
                                viewModel = searchViewModel,
                                onOpenBook = { bookId ->
                                    navController.navigate(DetailsRoute(bookId))
                                },
                                onOpenFavorites = {
                                    navController.navigate(FavoritesRoute)
                                },
                            )
                        }
                        composable<FavoritesRoute> {
                            val favoritesViewModel: FavoritesViewModel = viewModel(
                                factory = favoritesViewModelFactory(repository),
                            )
                            FavoritesScreen(
                                viewModel = favoritesViewModel,
                                onBack = {
                                    navController.popBackStack(SearchRoute, inclusive = false)
                                },
                                onOpenBook = { bookId ->
                                    navController.navigate(DetailsRoute(bookId))
                                },
                            )
                        }
                        composable<DetailsRoute> { backStackEntry ->
                            val route = backStackEntry.toRoute<DetailsRoute>()
                            val detailsViewModel: DetailsViewModel = viewModel(
                                key = "details-${route.bookId}",
                                factory = detailsViewModelFactory(repository, route.bookId),
                            )
                            DetailsScreen(
                                viewModel = detailsViewModel,
                                onBack = { navController.popBackStack() },
                            )
                        }
                    }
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

private fun detailsViewModelFactory(repository: BooksRepository, bookId: String) =
    object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            DetailsViewModel(repository, bookId) as T
    }

private fun favoritesViewModelFactory(repository: BooksRepository) =
    object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            FavoritesViewModel(repository) as T
    }
