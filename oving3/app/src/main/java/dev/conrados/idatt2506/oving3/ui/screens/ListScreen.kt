package dev.conrados.idatt2506.oving3.ui.screens

import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import dev.conrados.idatt2506.oving3.model.Friend
import dev.conrados.idatt2506.oving3.repository.FriendRepository

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListScreen(
    onAdd: () -> Unit,
    onEdit: (Friend) -> Unit
) {
    val friends = FriendRepository.list()
    val skipFirstSelection = remember { mutableStateOf(true) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Venner") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = onAdd) { Text("+") }
        }
    ) { inner ->
        Box(Modifier.fillMaxSize().padding(inner)) {
            Column(Modifier.fillMaxSize().padding(16.dp)) {
                AndroidView(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                    factory = { context ->
                        Spinner(context).apply {
                            val names = friends.map { it.name }
                            adapter = ArrayAdapter(context, android.R.layout.simple_spinner_dropdown_item, names)
                            onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                                override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                                    if (skipFirstSelection.value) {
                                        skipFirstSelection.value = false
                                        return
                                    }
                                    if (position in friends.indices) onEdit(friends[position])
                                }
                                override fun onNothingSelected(parent: AdapterView<*>?) {}
                            }
                        }
                    },
                    update = { spinner ->
                        skipFirstSelection.value = true
                        val names = friends.map { it.name }
                        spinner.adapter = ArrayAdapter(spinner.context, android.R.layout.simple_spinner_dropdown_item, names)
                    }
                )

                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(friends, key = { it.id }) { f ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                                .clickable { onEdit(f) }
                        ) {
                            Column(Modifier.padding(16.dp)) {
                                Text(f.name)
                                Text(f.birthDate)
                            }
                        }
                    }
                }
            }
        }
    }
}
