package com.example.rickandmorty_lab8.di

import com.example.rickandmorty_lab8.data.CharacterRepository
import com.example.rickandmorty_lab8.data.NetworkCharacterRepository
import com.example.rickandmorty_lab8.network.RickAndMortyApi
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

interface AppContainer {
    val characterRepository: CharacterRepository
}

class DefaultAppContainer : AppContainer {
    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl("https://rickandmortyapi.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val api: RickAndMortyApi by lazy {
        retrofit.create(RickAndMortyApi::class.java)
    }

    override val characterRepository: CharacterRepository by lazy {
        NetworkCharacterRepository(api)
    }
}
