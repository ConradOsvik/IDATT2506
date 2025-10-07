package dev.conrados.idatt2506.oving3

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import dev.conrados.idatt2506.oving3.repository.FriendRepository
import dev.conrados.idatt2506.oving3.ui.theme.Oving3Theme
import dev.conrados.idatt2506.oving3.util.millisToIsoDate

class AddFriendActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Oving3Theme {
                var name by remember { mutableStateOf(TextFieldValue("")) }
                var birthDate by remember { mutableStateOf("") }
                var showDatePicker by remember { mutableStateOf(false) }
                val dateState = rememberDatePickerState()

                if (showDatePicker) {
                    DatePickerDialog(
                        onDismissRequest = { showDatePicker = false },
                        confirmButton = {
                            TextButton(onClick = {
                                val millis = dateState.selectedDateMillis
                                if (millis != null) birthDate = millisToIsoDate(millis)
                                showDatePicker = false
                            }) { Text("OK") }
                        },
                        dismissButton = {
                            TextButton(onClick = { showDatePicker = false }) { Text("Avbryt") }
                        }
                    ) {
                        DatePicker(state = dateState)
                    }
                }

                Scaffold(
                    topBar = { TopAppBar(title = { Text("Legg til venn") }) }
                ) { inner ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(inner)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            modifier = Modifier.fillMaxWidth(),
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Navn") },
                            singleLine = true
                        )
                        OutlinedTextField(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showDatePicker = true },
                            value = birthDate,
                            onValueChange = { birthDate = it },
                            label = { Text("Fødselsdato (yyyy-MM-dd)") },
                            readOnly = true,
                            singleLine = true
                        )
                        Button(
                            onClick = {
                                if (name.text.isNotBlank() && birthDate.isNotBlank()) {
                                    FriendRepository.add(name.text, birthDate)
                                    finish()
                                }
                            },
                            enabled = name.text.isNotBlank() && birthDate.isNotBlank(),
                            contentPadding = PaddingValues(12.dp)
                        ) { Text("Lagre") }

                        TextButton(onClick = { finish() }) { Text("Avbryt") }
                    }
                }
            }
        }
    }
}
