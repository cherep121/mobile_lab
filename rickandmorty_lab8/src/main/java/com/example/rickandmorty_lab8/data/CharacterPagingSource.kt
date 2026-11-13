package com.example.rickandmorty_lab8.data

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.example.rickandmorty_lab8.model.Character
import com.example.rickandmorty_lab8.network.RickAndMortyApi
import com.example.rickandmorty_lab8.network.dto.toModel

class CharacterPagingSource(
    private val api: RickAndMortyApi,
) : PagingSource<Int, Character>() {
    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Character> {
        val page = params.key ?: 1
        return try {
            val response = api.getCharacters(page)
            LoadResult.Page(
                data = response.results.map { it.toModel() },
                prevKey = if (page == 1) null else page - 1,
                nextKey = if (response.info.next == null) null else page + 1,
            )
        } catch (error: Exception) {
            LoadResult.Error(error)
        }
    }

    override fun getRefreshKey(state: PagingState<Int, Character>): Int? {
        val anchor = state.anchorPosition ?: return null
        val page = state.closestPageToPosition(anchor)
        return page?.prevKey?.plus(1) ?: page?.nextKey?.minus(1)
    }
}
