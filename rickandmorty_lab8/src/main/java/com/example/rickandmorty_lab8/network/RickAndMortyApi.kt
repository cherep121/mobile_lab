package com.example.rickandmorty_lab8.network

import com.example.rickandmorty_lab8.network.dto.CharacterDto
import com.example.rickandmorty_lab8.network.dto.CharacterPageDto
import com.example.rickandmorty_lab8.network.dto.EpisodeDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.Url

interface RickAndMortyApi {
    @GET("api/character")
    suspend fun getCharacters(@Query("page") page: Int): CharacterPageDto

    @GET("api/character/{id}")
    suspend fun getCharacter(@Path("id") id: Int): CharacterDto

    @GET
    suspend fun getEpisode(@Url url: String): EpisodeDto
}
