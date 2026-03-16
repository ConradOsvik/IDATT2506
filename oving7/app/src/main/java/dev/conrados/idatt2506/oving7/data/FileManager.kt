package dev.conrados.idatt2506.oving7.data

import android.content.Context
import dev.conrados.idatt2506.oving7.R
import java.io.*

class FileManager(private val context: Context) {
    private val dir: File = context.filesDir

    fun readMoviesFromRaw(): List<Movie> {
        val movies = mutableListOf<Movie>()
        try {
            val inputStream: InputStream = context.resources.openRawResource(R.raw.movies)
            val reader = BufferedReader(InputStreamReader(inputStream))
            reader.use {
                var line = it.readLine()
                while (line != null) {
                    val parts = line.split("|")
                    if (parts.size >= 3) {
                        val title = parts[0]
                        val director = parts[1]
                        val actors = parts[2].split(",").map { actor -> actor.trim() }
                        movies.add(Movie(title, director, actors))
                    }
                    line = it.readLine()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return movies
    }

    fun writeMoviesToFile(movies: List<Movie>) {
        try {
            val file = File(dir, "exported_movies.txt")
            val writer = PrintWriter(file)
            writer.use {
                for (movie in movies) {
                    it.println("${movie.title}|${movie.director}|${movie.actors.joinToString(",")}")
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun readMoviesFromFile(): List<Movie> {
        val movies = mutableListOf<Movie>()
        try {
            val file = File(dir, "exported_movies.txt")
            if (file.exists()) {
                val reader = BufferedReader(FileReader(file))
                reader.use {
                    var line = it.readLine()
                    while (line != null) {
                        val parts = line.split("|")
                        if (parts.size >= 3) {
                            val title = parts[0]
                            val director = parts[1]
                            val actors = parts[2].split(",").map { actor -> actor.trim() }
                            movies.add(Movie(title, director, actors))
                        }
                        line = it.readLine()
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return movies
    }
}

