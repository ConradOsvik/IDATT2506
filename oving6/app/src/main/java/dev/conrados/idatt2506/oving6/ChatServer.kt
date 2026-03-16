package dev.conrados.idatt2506.oving6

import android.util.Log
import kotlinx.coroutines.*
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.PrintWriter
import java.net.ServerSocket
import java.net.Socket

class ChatServer(
    private val port: Int = 12345,
    private val onMessageReceived: (String) -> Unit,
    private val onClientConnected: (String) -> Unit,
    private val onClientDisconnected: (String) -> Unit,
    private val onError: (String) -> Unit
) {
    private var serverSocket: ServerSocket? = null
    private val clients = mutableListOf<ClientHandler>()
    private var isRunning = false
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    fun start() {
        scope.launch {
            try {
                isRunning = true
                serverSocket = ServerSocket(port)
                Log.d(TAG, "Server started on port $port")
                onClientConnected("Server started on port $port")

                while (isRunning) {
                    try {
                        val clientSocket = serverSocket?.accept()
                        clientSocket?.let {
                            val clientHandler = ClientHandler(it)
                            clients.add(clientHandler)
                            clientHandler.start()
                            Log.d(TAG, "Client connected: ${it.inetAddress.hostAddress}")
                            onClientConnected("Client connected: ${it.inetAddress.hostAddress}")
                        }
                    } catch (e: Exception) {
                        if (isRunning) {
                            Log.e(TAG, "Error accepting client", e)
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Server error", e)
                onError("Server error: ${e.message}")
            }
        }
    }

    fun sendMessage(message: String) {
        scope.launch {
            clients.forEach { client ->
                client.sendMessage(message)
            }
        }
    }

    fun stop() {
        isRunning = false
        scope.launch {
            clients.forEach { it.close() }
            clients.clear()
            serverSocket?.close()
            serverSocket = null
        }
    }

    inner class ClientHandler(private val socket: Socket) {
        private var writer: PrintWriter? = null
        private var reader: BufferedReader? = null
        private var isActive = true

        fun start() {
            scope.launch {
                try {
                    writer = PrintWriter(socket.getOutputStream(), true)
                    reader = BufferedReader(InputStreamReader(socket.getInputStream()))

                    while (isActive) {
                        val message = reader?.readLine()
                        if (message != null) {
                            Log.d(TAG, "Received from client: $message")
                            onMessageReceived(message)
                            broadcastMessage(message)
                        } else {
                            break
                        }
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Client handler error", e)
                } finally {
                    close()
                    clients.remove(this@ClientHandler)
                    onClientDisconnected("Client disconnected")
                }
            }
        }

        fun sendMessage(message: String) {
            try {
                writer?.println(message)
            } catch (e: Exception) {
                Log.e(TAG, "Error sending message to client", e)
            }
        }

        private fun broadcastMessage(message: String) {
            clients.forEach { client ->
                if (client != this) {
                    client.sendMessage(message)
                }
            }
        }

        fun close() {
            isActive = false
            try {
                reader?.close()
                writer?.close()
                socket.close()
            } catch (e: Exception) {
                Log.e(TAG, "Error closing client connection", e)
            }
        }
    }

    companion object {
        private const val TAG = "ChatServer"
    }
}

