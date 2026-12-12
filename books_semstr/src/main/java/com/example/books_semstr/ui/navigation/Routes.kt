package com.example.books_semstr.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
data object SearchRoute

@Serializable
data object FavoritesRoute

@Serializable
data class DetailsRoute(val bookId: String)
