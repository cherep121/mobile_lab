package com.example.rickandmorty_lab8.data

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.example.rickandmorty_lab8.model.Character
import com.example.rickandmorty_lab8.model.CharacterDetails
import com.example.rickandmorty_lab8.network.RickAndMortyApi
import com.example.rickandmorty_lab8.network.dto.toModel
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow

interface CharacterRepository {
    fun characters(): Flow<PagingData<Character>>
    suspend fun characterDetails(id: Int): CharacterDetails
}

class NetworkCharacterRepository(
    private val api: RickAndMortyApi,
) : CharacterRepository {
    override fun characters(): Flow<PagingData<Character>> = Pager(
        config = PagingConfig(pageSize = 20, prefetchDistance = 5),
        pagingSourceFactory = { CharacterPagingSource(api) },
    ).flow

    override suspend fun characterDetails(id: Int): CharacterDetails = coroutineScope {
        val character = api.getCharacter(id).toModel()
        val episodes = character.episodeUrls.map { url ->
            async { api.getEpisode(url).toModel() }
        }.awaitAll().sortedBy { it.id }
        CharacterDetails(character, episodes)
    }
}
