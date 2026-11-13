package com.example.rickandmorty_lab8.network.dto

import com.example.rickandmorty_lab8.model.Character
import com.example.rickandmorty_lab8.model.Episode
import com.google.gson.annotations.SerializedName

data class CharacterPageDto(
    val info: PageInfoDto,
    val results: List<CharacterDto>,
)

data class PageInfoDto(
    val pages: Int,
    val next: String?,
    val prev: String?,
)

data class CharacterDto(
    val id: Int,
    val name: String,
    val status: String,
    val species: String,
    val type: String,
    val gender: String,
    val origin: NamedResourceDto,
    val location: NamedResourceDto,
    @SerializedName("image") val imageUrl: String,
    @SerializedName("episode") val episodeUrls: List<String>,
)

data class NamedResourceDto(val name: String)

data class EpisodeDto(
    val id: Int,
    val name: String,
    @SerializedName("episode") val code: String,
    @SerializedName("air_date") val airDate: String,
)

fun CharacterDto.toModel() = Character(
    id = id,
    name = name,
    status = status,
    species = species,
    type = type,
    gender = gender,
    origin = origin.name,
    location = location.name,
    imageUrl = imageUrl,
    episodeUrls = episodeUrls,
)

fun EpisodeDto.toModel() = Episode(
    id = id,
    name = name,
    code = code,
    airDate = airDate,
)
