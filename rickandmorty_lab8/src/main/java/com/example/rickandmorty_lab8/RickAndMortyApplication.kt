package com.example.rickandmorty_lab8

import android.app.Application
import com.example.rickandmorty_lab8.di.AppContainer
import com.example.rickandmorty_lab8.di.DefaultAppContainer

class RickAndMortyApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer()
    }
}
