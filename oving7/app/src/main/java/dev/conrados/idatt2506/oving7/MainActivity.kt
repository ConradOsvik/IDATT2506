package dev.conrados.idatt2506.oving7

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import dev.conrados.idatt2506.oving7.data.DatabaseManager
import dev.conrados.idatt2506.oving7.data.FileManager
import dev.conrados.idatt2506.oving7.data.PreferenceManager
import dev.conrados.idatt2506.oving7.ui.theme.Oving7Theme

class MainActivity : ComponentActivity() {
    private lateinit var databaseManager: DatabaseManager
    private lateinit var fileManager: FileManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize managers
        databaseManager = DatabaseManager(this)
        fileManager = FileManager(this)

        // Load movies from raw resource
        val movies = fileManager.readMoviesFromRaw()

        // Clear and populate database
        databaseManager.clear()
        for (movie in movies) {
            databaseManager.insertMovie(movie.title, movie.director, movie.actors)
        }

        // Write movies to local file
        fileManager.writeMoviesToFile(movies)

        enableEdgeToEdge()
        updateContent()
    }

    override fun onResume() {
        super.onResume()
        updateContent()
    }

    private fun updateContent() {
        setContent {
            Oving7Theme {
                val preferenceManager = remember { PreferenceManager(this) }
                val backgroundColor = preferenceManager.getBackgroundColor()
                MovieApp(databaseManager, backgroundColor)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MovieApp(databaseManager: DatabaseManager, backgroundColor: String) {
    val context = LocalContext.current
    var selectedView by remember { mutableStateOf("all_movies") }
    var selectedDirector by remember { mutableStateOf<String?>(null) }
    var selectedMovie by remember { mutableStateOf<String?>(null) }
    var showDirectorDialog by remember { mutableStateOf(false) }
    var showMovieDialog by remember { mutableStateOf(false) }


    // Define color scheme based on selection
    val (bgColor, buttonColor, cardColor) = when (backgroundColor) {
        "light_blue" -> Triple(
            Color(0xFFBBDEFB),  // Light blue background
            Color(0xFF64B5F6),  // Medium blue buttons
            Color(0xFFE3F2FD)   // Very light blue card
        )
        "light_green" -> Triple(
            Color(0xFFC8E6C9),  // Light green background
            Color(0xFF81C784),  // Medium green buttons
            Color(0xFFE8F5E9)   // Very light green card
        )
        "light_pink" -> Triple(
            Color(0xFFF8BBD0),  // Light pink background
            Color(0xFFF06292),  // Medium pink buttons
            Color(0xFFFCE4EC)   // Very light pink card
        )
        "light_yellow" -> Triple(
            Color(0xFFFFF9C4),  // Light yellow background
            Color(0xFFFFD54F),  // Medium yellow buttons
            Color(0xFFFFFDE7)   // Very light yellow card
        )
        else -> Triple(
            Color(0xFFBBDEFB),  // Default light blue
            Color(0xFF64B5F6),
            Color(0xFFE3F2FD)
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Film Database") },
                actions = {
                    IconButton(onClick = {
                        context.startActivity(Intent(context, SettingsActivity::class.java))
                    }) {
                        Text("⚙", style = MaterialTheme.typography.headlineMedium)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(bgColor)
                .padding(padding)
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { selectedView = "all_movies" },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = buttonColor
                    )
                ) {
                    Text("Alle filmer", style = MaterialTheme.typography.bodySmall)
                }
                Button(
                    onClick = { selectedView = "all_directors" },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = buttonColor
                    )
                ) {
                    Text("Regissører", style = MaterialTheme.typography.bodySmall)
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { showDirectorDialog = true },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = buttonColor
                    )
                ) {
                    Text("Filmer av regissør", style = MaterialTheme.typography.bodySmall)
                }
                Button(
                    onClick = { showMovieDialog = true },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = buttonColor
                    )
                ) {
                    Text("Skuespillere", style = MaterialTheme.typography.bodySmall)
                }
            }

            Card(
                modifier = Modifier.fillMaxSize(),
                colors = CardDefaults.cardColors(
                    containerColor = cardColor
                )
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    when (selectedView) {
                        "all_movies" -> {
                            val movies = databaseManager.getAllMovies()
                            items(movies) { movie ->
                                Text(
                                    text = movie,
                                    modifier = Modifier.padding(vertical = 4.dp)
                                )
                            }
                        }
                        "all_directors" -> {
                            val directors = databaseManager.getAllDirectors()
                            items(directors) { director ->
                                Text(
                                    text = director,
                                    modifier = Modifier.padding(vertical = 4.dp)
                                )
                            }
                        }
                        "movies_by_director" -> {
                            selectedDirector?.let { director ->
                                val movies = databaseManager.getMoviesByDirector(director)
                                item {
                                    Text(
                                        text = "Filmer av $director:",
                                        style = MaterialTheme.typography.titleMedium,
                                        modifier = Modifier.padding(bottom = 8.dp)
                                    )
                                }
                                items(movies) { movie ->
                                    Text(
                                        text = movie,
                                        modifier = Modifier.padding(vertical = 4.dp)
                                    )
                                }
                            }
                        }
                        "actors_in_movie" -> {
                            selectedMovie?.let { movie ->
                                val actors = databaseManager.getActorsByMovie(movie)
                                item {
                                    Text(
                                        text = "Skuespillere i $movie:",
                                        style = MaterialTheme.typography.titleMedium,
                                        modifier = Modifier.padding(bottom = 8.dp)
                                    )
                                }
                                items(actors) { actor ->
                                    Text(
                                        text = actor,
                                        modifier = Modifier.padding(vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showDirectorDialog) {
            val directors = databaseManager.getAllDirectors()
            AlertDialog(
                onDismissRequest = { showDirectorDialog = false },
                title = { Text("Velg regissør") },
                text = {
                    LazyColumn {
                        items(directors) { director ->
                            TextButton(
                                onClick = {
                                    selectedDirector = director
                                    selectedView = "movies_by_director"
                                    showDirectorDialog = false
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(director)
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showDirectorDialog = false }) {
                        Text("Avbryt")
                    }
                }
            )
        }

        if (showMovieDialog) {
            val movies = databaseManager.getAllMovies()
            AlertDialog(
                onDismissRequest = { showMovieDialog = false },
                title = { Text("Velg film") },
                text = {
                    LazyColumn {
                        items(movies) { movie ->
                            val movieTitle = movie.split(" - ")[0]
                            TextButton(
                                onClick = {
                                    selectedMovie = movieTitle
                                    selectedView = "actors_in_movie"
                                    showMovieDialog = false
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(movieTitle)
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showMovieDialog = false }) {
                        Text("Avbryt")
                    }
                }
            )
        }
    }
}