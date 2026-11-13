package com.example.rickandmorty_lab8

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.rickandmorty_lab8.ui.characters.CharactersScreen
import com.example.rickandmorty_lab8.ui.characters.CharactersViewModel
import com.example.rickandmorty_lab8.ui.characters.CharactersViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val repository = (application as RickAndMortyApplication).container.characterRepository
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Color(0xFF9BE564),
                    secondary = Color(0xFF57C8FF),
                    surface = Color(0xFF172026),
                    background = Color(0xFF0E1519),
                ),
            ) {
                val viewModel: CharactersViewModel = viewModel(
                    factory = CharactersViewModelFactory(repository),
                )
                CharactersScreen(
                    viewModel = viewModel,
                    onCharacterClick = {},
                )
            }
        }
    }
}
