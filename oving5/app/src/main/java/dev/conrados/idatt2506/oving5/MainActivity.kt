package dev.conrados.idatt2506.oving5

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.conrados.idatt2506.oving5.ui.theme.Oving5Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Oving5Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    GameScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun GameScreen(
    modifier: Modifier = Modifier,
    viewModel: GameViewModel = viewModel()
) {
    val state by viewModel.state.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Tallspill",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(top = 32.dp, bottom = 16.dp)
        )

        if (!state.gameStarted) {
            // Registration form
            RegistrationForm(
                navn = state.navn,
                kortnummer = state.kortnummer,
                onNavnChange = viewModel::updateNavn,
                onKortnummerChange = viewModel::updateKortnummer,
                onStartGame = viewModel::startNewGame,
                isLoading = state.isLoading
            )
        } else {
            // Game interface
            GameInterface(
                guess = state.guess,
                onGuessChange = viewModel::updateGuess,
                onMakeGuess = viewModel::makeGuess,
                onResetGame = viewModel::resetGame,
                isLoading = state.isLoading
            )
        }

        // Server message display
        if (state.serverMessage.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                )
            ) {
                Text(
                    text = state.serverMessage,
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center
                )
            }
        }

        if (state.isLoading) {
            CircularProgressIndicator()
        }
    }
}

@Composable
fun RegistrationForm(
    navn: String,
    kortnummer: String,
    onNavnChange: (String) -> Unit,
    onKortnummerChange: (String) -> Unit,
    onStartGame: () -> Unit,
    isLoading: Boolean
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Registrer deg for å spille",
            style = MaterialTheme.typography.titleMedium
        )

        OutlinedTextField(
            value = navn,
            onValueChange = onNavnChange,
            label = { Text("Navn") },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isLoading,
            singleLine = true
        )

        OutlinedTextField(
            value = kortnummer,
            onValueChange = onKortnummerChange,
            label = { Text("Kortnummer") },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isLoading,
            singleLine = true
        )

        Button(
            onClick = onStartGame,
            modifier = Modifier.fillMaxWidth(),
            enabled = !isLoading && navn.isNotEmpty() && kortnummer.isNotEmpty()
        ) {
            Text("Start nytt spill")
        }
    }
}

@Composable
fun GameInterface(
    guess: String,
    onGuessChange: (String) -> Unit,
    onMakeGuess: () -> Unit,
    onResetGame: () -> Unit,
    isLoading: Boolean
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        OutlinedTextField(
            value = guess,
            onValueChange = onGuessChange,
            label = { Text("Ditt tall") },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isLoading,
            singleLine = true
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onMakeGuess,
                modifier = Modifier.weight(1f),
                enabled = !isLoading && guess.isNotEmpty()
            ) {
                Text("Gjett")
            }

            OutlinedButton(
                onClick = onResetGame,
                modifier = Modifier.weight(1f),
                enabled = !isLoading
            ) {
                Text("Nytt spill")
            }
        }
    }
}