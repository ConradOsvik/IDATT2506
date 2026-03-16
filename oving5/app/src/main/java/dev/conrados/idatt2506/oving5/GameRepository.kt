package dev.conrados.idatt2506.oving5

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.URLEncoder

class GameRepository {
    private val TAG = "GameRepository"
    private val BASE_URL = "https://bigdata.idi.ntnu.no/mobil/tallspill.jsp"

    // Cookie storage for maintaining session
    private val cookieStore = mutableListOf<Cookie>()

    private val cookieJar = object : CookieJar {
        override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
            Log.d(TAG, "Saving ${cookies.size} cookies from server")
            cookieStore.clear()
            cookieStore.addAll(cookies)
            cookies.forEach { cookie ->
                Log.d(TAG, "Cookie: ${cookie.name} = ${cookie.value}")
            }
        }

        override fun loadForRequest(url: HttpUrl): List<Cookie> {
            Log.d(TAG, "Loading ${cookieStore.size} cookies for request")
            return cookieStore
        }
    }

    private val client = OkHttpClient.Builder()
        .cookieJar(cookieJar)
        .build()

    suspend fun startNewGame(navn: String, kortnummer: String): String = withContext(Dispatchers.IO) {
        try {
            // Clear cookies to start fresh
            cookieStore.clear()

            // URL encode the parameters to handle special characters and spaces
            val encodedNavn = URLEncoder.encode(navn, "UTF-8")
            val encodedKortnummer = URLEncoder.encode(kortnummer, "UTF-8")

            val url = "$BASE_URL?navn=$encodedNavn&kortnummer=$encodedKortnummer"
            Log.d(TAG, "Starting new game - URL: $url")

            val request = Request.Builder()
                .url(url)
                .build()

            val response = client.newCall(request).execute()
            val responseBody = response.body?.string() ?: "No response"

            Log.d(TAG, "Server response: $responseBody")
            responseBody
        } catch (e: Exception) {
            Log.e(TAG, "Error starting new game", e)
            "Feil: ${e.message}"
        }
    }

    suspend fun guessNumber(tall: Int): String = withContext(Dispatchers.IO) {
        try {
            val url = "$BASE_URL?tall=$tall"
            Log.d(TAG, "Guessing number - URL: $url")

            val request = Request.Builder()
                .url(url)
                .build()

            val response = client.newCall(request).execute()
            val responseBody = response.body?.string() ?: "No response"

            Log.d(TAG, "Server response: $responseBody")
            responseBody
        } catch (e: Exception) {
            Log.e(TAG, "Error guessing number", e)
            "Feil: ${e.message}"
        }
    }
}

