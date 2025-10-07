package dev.conrados.idatt2506.oving4

import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.conrados.idatt2506.oving4.data.sampleItems
import dev.conrados.idatt2506.oving4.ui.components.DetailPane
import dev.conrados.idatt2506.oving4.ui.components.TitlesList
import dev.conrados.idatt2506.oving4.ui.theme.Oving4Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Oving4Theme {
                App()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun App() {
    val items = remember { sampleItems() }
    var selectedIndex by rememberSaveable { mutableIntStateOf(0) }
    val hasItems = items.isNotEmpty()
    val idx = if (hasItems) selectedIndex.coerceIn(0, items.lastIndex) else 0

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Oving 4") },
                actions = {
                    TextButton(
                        enabled = hasItems,
                        onClick = {
                            if (hasItems) selectedIndex = if (idx - 1 >= 0) idx - 1 else items.lastIndex
                        }
                    ) { Text("Forrige") }
                    TextButton(
                        enabled = hasItems,
                        onClick = {
                            if (hasItems) selectedIndex = if (idx + 1 <= items.lastIndex) idx + 1 else 0
                        }
                    ) { Text("Neste") }
                }
            )
        },
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
        if (isLandscape) {
            Row(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
            ) {
                TitlesList(
                    items = items,
                    selectedIndex = idx,
                    onItemClick = { selectedIndex = it },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(1.dp)
                        .background(MaterialTheme.colorScheme.outlineVariant)
                )
                if (hasItems) {
                    DetailPane(
                        item = items[idx],
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .padding(16.dp)
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) { Text("No items") }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
            ) {
                if (hasItems) {
                    DetailPane(
                        item = items[idx],
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(16.dp)
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) { Text("No items") }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                TitlesList(
                    items = items,
                    selectedIndex = idx,
                    onItemClick = { selectedIndex = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 400)
@Composable
private fun PortraitPreview() {
    Oving4Theme { App() }
}

@Preview(showBackground = true, widthDp = 800, heightDp = 400)
@Composable
private fun LandscapePreview() {
    Oving4Theme { App() }
}
