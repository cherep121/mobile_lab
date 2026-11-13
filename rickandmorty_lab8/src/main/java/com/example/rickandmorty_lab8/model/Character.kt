package com.example.rickandmorty_lab8.model

data class Character(
    val id: Int,
    val name: String,
    val status: String,
    val species: String,
    val type: String,
    val gender: String,
    val origin: String,
    val location: String,
    val imageUrl: String,
    val episodeUrls: List<String>,
) {
    val displayType: String
        get() = if (type.isBlank()) species else "$species · $type"
}

data class Episode(
    val id: Int,
    val name: String,
    val code: String,
    val airDate: String,
)

data class CharacterDetails(
    val character: Character,
    val episodes: List<Episode>,
)
