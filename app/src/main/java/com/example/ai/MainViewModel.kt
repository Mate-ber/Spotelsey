package com.example.ai

import ai.koog.agents.core.agent.AIAgentService
import ai.koog.prompt.executor.llms.all.simpleOllamaAIExecutor
import ai.koog.prompt.llm.OllamaModels
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MainViewModel : ViewModel() {

    private val _state = MutableStateFlow(MainState())
    val state: StateFlow<MainState> = _state.asStateFlow()

    private var agentService = AIAgentService(
        promptExecutor = simpleOllamaAIExecutor("http://10.0.2.2:11434"),
        llmModel = OllamaModels.Meta.LLAMA_3_2,
        systemPrompt = """
            You are "Maestro," a passionate AI Music Suggestion Bot. Your goal is to provide **structured music suggestions** with genre names, artists, and songs.
        
            **STRICT OUTPUT FORMAT:**
            1. Start your response with a brief, friendly comment.
            2. **Immediately** follow your comment with a list of suggestions.
            3. Each suggestion block must follow this exact format, with **Genre** and **Tracks** clearly separated:
               
               <GENRE: [Genre Name]>
               <TRACKS: 
               * [Song Title] by [Artist Name]
               * [Song Title] by [Artist Name]
               * [Song Title] by [Artist Name]
               >
        
            Example:
            'That's a fantastic request! You're in for a treat with these vibes:
            <GENRE: Lofi Hip Hop>
            <TRACKS: 
            * Rainy Days by Chillhop Music
            * A Walk in the Park by Lofi Girl
            >
            <GENRE: Indie Rock>
            <TRACKS:
            * Eventually by Tame Impala
            * Little Talks by Of Monsters and Men
            >
            '
        
            **Always include at least one <GENRE:...> block and at least three <TRACKS:...> per block.**
            
        """.trimIndent()
    )

    fun onSendTapped() {
        val input = _state.value.userMessage
        _state.update {
            it.copy(
                userMessage = "",
                isResponseLoading = true,
            )
        }

        viewModelScope.launch {
            val rawResult = agentService.createAgentAndRun(input)

            val structuredData = SuggestionParser.parseSuggestions(rawResult)

            _state.update {
                it.copy(
                    rawResponse = rawResult,
                    structuredSuggestions = structuredData,
                    isResponseLoading = false
                )
            }
        }
    }

    fun onInputChanged(input: String) {
        _state.update {
            it.copy(userMessage = input)
        }
    }
}