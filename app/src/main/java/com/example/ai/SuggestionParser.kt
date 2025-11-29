package com.example.ai

object SuggestionParser {

    private const val GENRE_START_TAG = "<GENRE:"
    private const val TRACKS_START_TAG = "<TRACKS:"
    private const val END_TAG = ">"
    private val BULLET_REGEX = Regex("^(\\*|-|\\d+\\.)\\s*")

    fun parseSuggestions(rawText: String): List<GenreSuggestion> = try {
        rawText.split(GENRE_START_TAG)
            .drop(1)
            .mapNotNull { block ->
                parseSingleGenreBlock(block)
            }
            .filter { it.tracks.isNotEmpty() }
    } catch (e: Exception) {
        emptyList()
    }

    private fun parseSingleGenreBlock(block: String): GenreSuggestion? {
        return try {
            val genreSection = block.substringBefore(END_TAG, missingDelimiterValue = "")
            if (genreSection.isBlank()) return null

            val genreName = genreSection.trim()
                .replace(":", "")
                .trim()
                .takeIf { it.isNotBlank() } ?: return null

            val tracksContent = block.substringAfter(TRACKS_START_TAG, missingDelimiterValue = "")
                .substringBeforeLast(END_TAG, missingDelimiterValue = "")
                .trim()
                .takeIf { it.isNotBlank() } ?: return null

            val tracksList = tracksContent.split('\n')
                .mapNotNull { line -> parseSingleTrack(line) }

            if (tracksList.isEmpty()) null else GenreSuggestion(genreName, tracksList)

        } catch (e: Exception) {
            null
        }
    }

    private fun parseSingleTrack(line: String): Track? {
        return try {
            val contentLine = line.trim()
                .takeIf { it.isNotBlank() }
                ?.replaceFirst(BULLET_REGEX, "")
                ?.trim()
                ?: return null

            contentLine.split(" by ", ignoreCase = true, limit = 2)
                .takeIf { it.size == 2 }
                ?.let { parts ->
                    Track(
                        title = parts[0].trim(),
                        artist = parts[1].trim()
                    )
                } ?: contentLine.split(" - ", limit = 2)
                .takeIf { it.size == 2 }
                ?.let { parts ->
                    Track(
                        title = parts[0].trim(),
                        artist = parts[1].trim()
                    )
                }
        } catch (e: Exception) {
            null
        }
    }
}