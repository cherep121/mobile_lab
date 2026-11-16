package com.example.rickandmorty_lab8.data

import androidx.paging.PagingSource
import com.example.rickandmorty_lab8.network.RickAndMortyApi
import com.example.rickandmorty_lab8.network.dto.CharacterDto
import com.example.rickandmorty_lab8.network.dto.CharacterPageDto
import com.example.rickandmorty_lab8.network.dto.EpisodeDto
import com.example.rickandmorty_lab8.network.dto.NamedResourceDto
import com.example.rickandmorty_lab8.network.dto.PageInfoDto
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CharacterDataTest {
    @Test
    fun pagingSource_returnsFirstPageAndNextKey() = runBlocking {
        val source = CharacterPagingSource(FakeRickAndMortyApi())

        val result = source.load(
            PagingSource.LoadParams.Refresh(
                key = null,
                loadSize = 20,
                placeholdersEnabled = false,
            ),
        ) as PagingSource.LoadResult.Page

        assertEquals(listOf("Rick Sanchez"), result.data.map { it.name })
        assertNull(result.prevKey)
        assertEquals(2, result.nextKey)
    }

    @Test
    fun repository_loadsCharacterAndEpisodesInOneBatch() = runBlocking {
        val api = FakeRickAndMortyApi()
        val repository = NetworkCharacterRepository(api)

        val details = repository.characterDetails(1)

        assertEquals("Rick Sanchez", details.character.name)
        assertEquals(listOf("Pilot", "Lawnmower Dog"), details.episodes.map { it.name })
        assertEquals("1,2", api.requestedEpisodeIds)
    }
}

private class FakeRickAndMortyApi : RickAndMortyApi {
    var requestedEpisodeIds: String? = null

    override suspend fun getCharacters(page: Int): CharacterPageDto = CharacterPageDto(
        info = PageInfoDto(pages = 2, next = "page=2", prev = null),
        results = listOf(character()),
    )

    override suspend fun getCharacter(id: Int): CharacterDto = character()

    override suspend fun getEpisode(id: Int): EpisodeDto = episode(id)

    override suspend fun getEpisodes(ids: String): List<EpisodeDto> {
        requestedEpisodeIds = ids
        return ids.split(',').map { episode(it.toInt()) }
    }

    private fun character() = CharacterDto(
        id = 1,
        name = "Rick Sanchez",
        status = "Alive",
        species = "Human",
        type = "",
        gender = "Male",
        origin = NamedResourceDto("Earth"),
        location = NamedResourceDto("Citadel of Ricks"),
        imageUrl = "https://example.com/rick.png",
        episodeUrls = listOf(
            "https://rickandmortyapi.com/api/episode/1",
            "https://rickandmortyapi.com/api/episode/2",
        ),
    )

    private fun episode(id: Int) = EpisodeDto(
        id = id,
        name = if (id == 1) "Pilot" else "Lawnmower Dog",
        code = "S01E0$id",
        airDate = "December 2013",
    )
}
