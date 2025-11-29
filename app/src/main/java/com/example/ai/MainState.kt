package com.example.ai

data class Track(
    val title: String,
    val artist: String
)

data class GenreSuggestion(
    val genreName: String,
    val tracks: List<Track>
)

data class MainState(
    val rawResponse: String = "Welcome! I'm Maestro, your music suggestion bot.",
    val structuredSuggestions: List<GenreSuggestion> = emptyList(),
    val userMessage: String = "",
    val isResponseLoading: Boolean = false,
)