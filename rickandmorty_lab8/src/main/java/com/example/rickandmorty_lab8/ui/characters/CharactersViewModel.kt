package com.example.rickandmorty_lab8.ui.characters

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.example.rickandmorty_lab8.data.CharacterRepository
import com.example.rickandmorty_lab8.model.Character
import kotlinx.coroutines.flow.Flow

data class CharactersUiState(
    val characters: Flow<PagingData<Character>>,
)

class CharactersViewModel(
    repository: CharacterRepository,
) : ViewModel() {
    val uiState = CharactersUiState(
        characters = repository.characters().cachedIn(viewModelScope),
    )
}

class CharactersViewModelFactory(
    private val repository: CharacterRepository,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(CharactersViewModel::class.java))
        return CharactersViewModel(repository) as T
    }
}
