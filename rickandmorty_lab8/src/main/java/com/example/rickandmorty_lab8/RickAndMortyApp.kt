package com.example.rickandmorty_lab8

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.rickandmorty_lab8.data.CharacterRepository
import com.example.rickandmorty_lab8.ui.character.CharacterScreen
import com.example.rickandmorty_lab8.ui.character.CharacterViewModel
import com.example.rickandmorty_lab8.ui.character.CharacterViewModelFactory
import com.example.rickandmorty_lab8.ui.characters.CharactersScreen
import com.example.rickandmorty_lab8.ui.characters.CharactersViewModel
import com.example.rickandmorty_lab8.ui.characters.CharactersViewModelFactory

private const val CharactersRoute = "characters"
private const val CharacterRoute = "character/{characterId}"

@Composable
fun RickAndMortyApp(repository: CharacterRepository) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = CharactersRoute,
    ) {
        composable(CharactersRoute) {
            val viewModel: CharactersViewModel = viewModel(
                factory = CharactersViewModelFactory(repository),
            )
            CharactersScreen(
                viewModel = viewModel,
                onCharacterClick = { id -> navController.navigate("character/$id") },
            )
        }
        composable(
            route = CharacterRoute,
            arguments = listOf(
                navArgument("characterId") { type = NavType.IntType },
            ),
        ) { backStackEntry ->
            val characterId = backStackEntry.arguments?.getInt("characterId") ?: return@composable
            val viewModel: CharacterViewModel = viewModel(
                key = "character_$characterId",
                factory = CharacterViewModelFactory(characterId, repository),
            )
            CharacterScreen(
                viewModel = viewModel,
                onBack = navController::navigateUp,
            )
        }
    }
}
