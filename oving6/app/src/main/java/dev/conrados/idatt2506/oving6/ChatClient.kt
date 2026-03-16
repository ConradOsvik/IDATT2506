package dev.conrados.idatt2506.oving6

import android.util.Log
import kotlinx.coroutines.*
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.PrintWriter
import java.net.Socket

class ChatClient(
    private val serverIp: String,
    private val port: Int = 12345,
    private val onMessageReceived: (String) -> Unit,
    private val onConnected: () -> Unit,
    private val onDisconnected: () -> Unit,
    private val onError: (String) -> Unit
) {
    private var socket: Socket? = null
    private var writer: PrintWriter? = null
    private var reader: BufferedReader? = null
    private var isConnected = false
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    fun connect() {
        scope.launch {
            try {
                socket = Socket(serverIp, port)
                writer = PrintWriter(socket!!.getOutputStream(), true)
                reader = BufferedReader(InputStreamReader(socket!!.getInputStream()))
                isConnected = true

                Log.d(TAG, "Connected to server at $serverIp:$port")
                onConnected()

                while (isConnected) {
                    try {
                        val message = reader?.readLine()
                        if (message != null) {
                            Log.d(TAG, "Received from server: $message")
                            onMessageReceived(message)
                        } else {
                            break
                        }
                    } catch (e: Exception) {
                        if (isConnected) {
                            Log.e(TAG, "Error reading from server", e)
                            break
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Connection error", e)
                onError("Connection error: ${e.message}")
            } finally {
                disconnect()
            }
        }
    }

    fun sendMessage(message: String) {
        scope.launch {
            try {
                writer?.println(message)
                Log.d(TAG, "Sent to server: $message")
            } catch (e: Exception) {
                Log.e(TAG, "Error sending message", e)
                onError("Error sending message: ${e.message}")
            }
        }
    }

    fun disconnect() {
        isConnected = false
        scope.launch {
            try {
                reader?.close()
                writer?.close()
                socket?.close()
                onDisconnected()
            } catch (e: Exception) {
                Log.e(TAG, "Error disconnecting", e)
            }
        }
    }

    companion object {
        private const val TAG = "ChatClient"
    }
}

