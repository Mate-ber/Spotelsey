package com.example.ai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SuggestionParserTest {


    private val validRawResponse = """
        Hello there! I've curated a list of tunes just for you. Hope you find some new favorites!
        
        <GENRE: Cinematic Orchestral>
        <TRACKS:
        * Rise of the Maestro by Hans Zimmer
        * The Final Showdown by Two Steps From Hell
        * A New Beginning by Audiomachine
        >
        
        <GENRE: Bedroom Pop>
        <TRACKS:
        * Coffee Breath by Sofia Mills
        * Japanese Denim by Daniel Caesar
        * Best Interest by Tyler, The Creator
        >
        
        Some extra garbage text that should be ignored by the parser.
        
        <GENRE: Lo-Fi Study Beats>
        <TRACKS: 
        * Rainy Days by Chillhop Music
        * A Walk in the Park by Lofi Girl
        * Sunset View by Lofi Sleepers
        >
    """.trimIndent()

    private val responseWithMissingTracks = """
        Here is a broken block.
        <GENRE: Broken Pop>
        <TRACKS:
        * Title Only
        * Another Title Only
        >
    """.trimIndent()

    private val emptyResponse = ""


    @Test
    fun parseSuggestions_validInput_returnsCorrectStructure() {
        val result = SuggestionParser.parseSuggestions(validRawResponse)

        assertEquals(3, result.size)

        val cinematic = result.first()
        assertEquals("Cinematic Orchestral", cinematic.genreName)
        assertEquals(3, cinematic.tracks.size)
        assertEquals("Rise of the Maestro", cinematic.tracks.first().title)
        assertEquals("Hans Zimmer", cinematic.tracks.first().artist)

        val bedroomPop = result[1]
        assertEquals("Bedroom Pop", bedroomPop.genreName)
        assertEquals(3, bedroomPop.tracks.size)
        assertEquals("Japanese Denim", bedroomPop.tracks[1].title)
        assertEquals("Daniel Caesar", bedroomPop.tracks[1].artist)

        val lofi = result.last()
        assertEquals("Lo-Fi Study Beats", lofi.genreName)
        assertEquals(3, lofi.tracks.size)
        assertEquals("Sunset View", lofi.tracks.last().title)
        assertEquals("Lofi Sleepers", lofi.tracks.last().artist)
    }

    @Test
    fun parseSuggestions_inputWithExtraText_ignoresPreamblesAndFooters() {
        val result = SuggestionParser.parseSuggestions(validRawResponse)

        assertEquals(3, result.size)
    }

    @Test
    fun parseSuggestions_inputWithMalformedBlocks_returnsEmptyList() {
        val malformed = "<GENRE: No End Tag <TRACKS: * Track by Artist"
        val result = SuggestionParser.parseSuggestions(malformed)

        assertTrue(result.isEmpty())
    }

    @Test
    fun parseSuggestions_inputWithMissingArtists_stillParsesTrackTitle() {
        val result = SuggestionParser.parseSuggestions(responseWithMissingTracks)

        assertEquals(0, result.size)
    }

    @Test
    fun parseSuggestions_emptyInput_returnsEmptyList() {
        val result = SuggestionParser.parseSuggestions(emptyResponse)
        assertTrue(result.isEmpty())
    }
}