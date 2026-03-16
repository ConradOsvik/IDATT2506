package dev.conrados.idatt2506.oving6

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
    import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.conrados.idatt2506.oving6.ui.theme.Oving6Theme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private var chatServer: ChatServer? = null
    private var chatClient: ChatClient? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Oving6Theme {
                ChatApp(
                    onStartServer = { callback -> startServer(callback) },
                    onConnectClient = { ip, callback, onConnected, onError ->
                        connectClient(ip, callback, onConnected, onError)
                    },
                    onSendMessage = { message -> sendMessage(message) },
                    onStopConnection = { stopConnection() }
                )
            }
        }
    }

    private fun startServer(onMessageReceived: (String) -> Unit) {
        chatServer = ChatServer(
            onMessageReceived = onMessageReceived,
            onClientConnected = { msg -> onMessageReceived(msg) },
            onClientDisconnected = { msg -> onMessageReceived(msg) },
            onError = { msg -> onMessageReceived("Error: $msg") }
        )
        chatServer?.start()
    }

    private fun connectClient(serverIp: String, onMessageReceived: (String) -> Unit, onConnected: () -> Unit, onError: (String) -> Unit) {
        chatClient = ChatClient(
            serverIp = serverIp,
            onMessageReceived = onMessageReceived,
            onConnected = onConnected,
            onDisconnected = { onMessageReceived("Disconnected from server") },
            onError = onError
        )
        chatClient?.connect()
    }

    private fun sendMessage(message: String) {
        chatServer?.sendMessage(message)
        chatClient?.sendMessage(message)
    }

    private fun stopConnection() {
        chatServer?.stop()
        chatClient?.disconnect()
        chatServer = null
        chatClient = null
    }

    override fun onDestroy() {
        super.onDestroy()
        stopConnection()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatApp(
    onStartServer: ((String) -> Unit) -> Unit,
    onConnectClient: (String, (String) -> Unit, () -> Unit, (String) -> Unit) -> Unit,
    onSendMessage: (String) -> Unit,
    onStopConnection: () -> Unit
) {
    var mode by remember { mutableStateOf<ChatMode>(ChatMode.Selection) }
    val messagesState = remember { mutableStateListOf<ChatMessage>() }
    var messageInput by remember { mutableStateOf("") }
    var serverIp by remember { mutableStateOf("10.0.2.2") }
    var isConnected by remember { mutableStateOf(false) }
    var hasClientsConnected by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val onMessageReceived: (String) -> Unit = remember {
        { message ->
            Log.d("MainActivity", "onMessageReceived called with: $message")
            Log.d("MainActivity", "Current messages count: ${messagesState.size}")
            scope.launch {
                if (message.startsWith("Client connected:")) {
                    Log.d("MainActivity", "Setting hasClientsConnected = true")
                    hasClientsConnected = true
                }
                messagesState.add(ChatMessage(message, false))
                Log.d("MainActivity", "After add, messages count: ${messagesState.size}")
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        when(mode) {
                            ChatMode.Selection -> "Socket Chat"
                            ChatMode.Server -> "Server (Host)"
                            ChatMode.Client -> "Client"
                        }
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                actions = {
                    if (mode != ChatMode.Selection) {
                        TextButton(onClick = {
                            onStopConnection()
                            mode = ChatMode.Selection
                            messagesState.clear()
                            isConnected = false
                            hasClientsConnected = false
                        }) {
                            Text("Disconnect")
                        }
                    }
                }
            )
        }
    ) { padding ->
        when (mode) {
            ChatMode.Selection -> {
                SelectionScreen(
                    modifier = Modifier.padding(padding),
                    onServerSelected = {
                        mode = ChatMode.Server
                        isConnected = true
                        messagesState.clear()
                        hasClientsConnected = false
                        onStartServer(onMessageReceived)
                    },
                    onClientSelected = {
                        mode = ChatMode.Client
                        messagesState.clear()
                        isConnected = false
                    },
                    serverIp = serverIp,
                    onServerIpChange = { serverIp = it }
                )
            }
            ChatMode.Server, ChatMode.Client -> {
                ChatScreen(
                    modifier = Modifier.padding(padding),
                    messages = messagesState,
                    messageInput = messageInput,
                    onMessageInputChange = { messageInput = it },
                    onSendMessage = {
                        if (messageInput.isNotBlank()) {
                            val messageToSend = messageInput
                            messageInput = ""

                            if (mode == ChatMode.Client && !isConnected) {
                                Log.d("MainActivity", "Client not connected, connecting and sending: $messageToSend")
                                messagesState.add(ChatMessage(messageToSend, true))
                                Log.d("MainActivity", "Added message to UI, count: ${messagesState.size}")

                                onConnectClient(
                                    serverIp,
                                    onMessageReceived,
                                    {
                                        scope.launch {
                                            Log.d("MainActivity", "Client connected successfully")
                                            isConnected = true
                                            messagesState.add(ChatMessage("Connected to server", false))
                                            onSendMessage(messageToSend)
                                        }
                                    },
                                    { error ->
                                        scope.launch {
                                            Log.e("MainActivity", "Connection error: $error")
                                            messagesState.add(ChatMessage("Error: $error", false))
                                        }
                                    }
                                )
                            } else {
                                Log.d("MainActivity", "Sending message: $messageToSend")
                                messagesState.add(ChatMessage(messageToSend, true))
                                Log.d("MainActivity", "Messages count after add: ${messagesState.size}")
                                onSendMessage(messageToSend)
                            }
                        }
                    },
                    isConnected = isConnected,
                    isServer = mode == ChatMode.Server,
                    hasClientsConnected = hasClientsConnected
                )
            }
        }
    }
}

@Composable
fun SelectionScreen(
    modifier: Modifier = Modifier,
    onServerSelected: () -> Unit,
    onClientSelected: () -> Unit,
    serverIp: String,
    onServerIpChange: (String) -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Choose Mode",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 32.dp)
        )

        Button(
            onClick = onServerSelected,
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary
            )
        ) {
            Text("Start as Server (Host)", fontSize = 18.sp)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "OR",
            fontSize = 16.sp,
            color = Color.Gray,
            modifier = Modifier.padding(vertical = 8.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = serverIp,
            onValueChange = onServerIpChange,
            label = { Text("Server IP Address") },
            placeholder = { Text("10.0.2.2") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onClientSelected,
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.secondary
            )
        ) {
            Text("Connect as Client", fontSize = 18.sp)
        }

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "Note: Use 10.0.2.2 when connecting from emulator to host machine",
            fontSize = 12.sp,
            color = Color.Gray,
            modifier = Modifier.padding(top = 16.dp)
        )
    }
}

@Composable
fun ChatScreen(
    modifier: Modifier = Modifier,
    messages: List<ChatMessage>,
    messageInput: String,
    onMessageInputChange: (String) -> Unit,
    onSendMessage: () -> Unit,
    isConnected: Boolean,
    isServer: Boolean,
    hasClientsConnected: Boolean = false
) {
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Column(
        modifier = modifier.fillMaxSize()
    ) {
        if (isServer && !hasClientsConnected) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.secondaryContainer
            ) {
                Text(
                    text = "Waiting for clients to connect...",
                    modifier = Modifier.padding(12.dp),
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        } else if (!isServer && !isConnected) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.tertiaryContainer
            ) {
                Text(
                    text = "Send a message to connect to the server",
                    modifier = Modifier.padding(12.dp),
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(8.dp),
            state = listState
        ) {
            items(messages) { message ->
                MessageItem(message = message)
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = messageInput,
                onValueChange = onMessageInputChange,
                modifier = Modifier.weight(1f),
                placeholder = { Text("Type a message...") },
                maxLines = 3
            )

            Spacer(modifier = Modifier.width(8.dp))

            Button(
                onClick = onSendMessage,
                enabled = messageInput.isNotBlank(),
                modifier = Modifier.height(56.dp)
            ) {
                Text("Send")
            }
        }
    }
}

@Composable
fun MessageItem(message: ChatMessage) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = if (message.isSent) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = if (message.isSent)
                MaterialTheme.colorScheme.primary
            else
                MaterialTheme.colorScheme.secondaryContainer,
            modifier = Modifier.widthIn(max = 280.dp)
        ) {
            Column(
                modifier = Modifier.padding(12.dp)
            ) {
                Text(
                    text = message.text,
                    color = if (message.isSent)
                        MaterialTheme.colorScheme.onPrimary
                    else
                        MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }
    }
}

enum class ChatMode {
    Selection,
    Server,
    Client
}

