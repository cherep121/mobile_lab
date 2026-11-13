package com.example.rickandmorty_lab8.ui.character

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.rickandmorty_lab8.data.CharacterRepository
import com.example.rickandmorty_lab8.model.CharacterDetails
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface CharacterUiState {
    data object Loading : CharacterUiState
    data class Success(val details: CharacterDetails) : CharacterUiState
    data class Error(val message: String) : CharacterUiState
}

class CharacterViewModel(
    private val characterId: Int,
    private val repository: CharacterRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow<CharacterUiState>(CharacterUiState.Loading)
    val uiState: StateFlow<CharacterUiState> = _uiState.asStateFlow()

    init {
        loadCharacter()
    }

    fun loadCharacter() {
        viewModelScope.launch {
            _uiState.value = CharacterUiState.Loading
            _uiState.value = try {
                CharacterUiState.Success(repository.characterDetails(characterId))
            } catch (error: Exception) {
                CharacterUiState.Error(
                    error.localizedMessage ?: "Не удалось загрузить персонажа",
                )
            }
        }
    }
}

class CharacterViewModelFactory(
    private val characterId: Int,
    private val repository: CharacterRepository,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(CharacterViewModel::class.java))
        return CharacterViewModel(characterId, repository) as T
    }
}
