package dev.conrados.idatt2506.oving5

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class GameState(
    val gameStarted: Boolean = false,
    val serverMessage: String = "",
    val isLoading: Boolean = false,
    val navn: String = "",
    val kortnummer: String = "",
    val guess: String = ""
)

class GameViewModel : ViewModel() {
    private val repository = GameRepository()

    private val _state = MutableStateFlow(GameState())
    val state: StateFlow<GameState> = _state.asStateFlow()

    fun updateNavn(navn: String) {
        _state.value = _state.value.copy(navn = navn)
    }

    fun updateKortnummer(kortnummer: String) {
        _state.value = _state.value.copy(kortnummer = kortnummer)
    }

    fun updateGuess(guess: String) {
        _state.value = _state.value.copy(guess = guess)
    }

    fun startNewGame() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)

            val response = repository.startNewGame(
                _state.value.navn,
                _state.value.kortnummer
            )

            _state.value = _state.value.copy(
                gameStarted = true,
                serverMessage = response,
                isLoading = false,
                guess = ""
            )
        }
    }

    fun makeGuess() {
        viewModelScope.launch {
            val guessValue = _state.value.guess.toIntOrNull()
            if (guessValue == null) {
                _state.value = _state.value.copy(
                    serverMessage = "Ugyldig tall"
                )
                return@launch
            }

            _state.value = _state.value.copy(isLoading = true)

            val response = repository.guessNumber(guessValue)

            _state.value = _state.value.copy(
                serverMessage = response,
                isLoading = false,
                guess = ""
            )

            // Check if game is over (won or lost)
            if (response.contains("vunnet") || response.contains("ingen flere sjanser")) {
                _state.value = _state.value.copy(gameStarted = false)
            }
        }
    }

    fun resetGame() {
        _state.value = GameState()
    }
}

