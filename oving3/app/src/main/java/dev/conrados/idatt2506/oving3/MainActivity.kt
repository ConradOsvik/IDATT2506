package dev.conrados.idatt2506.oving3

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import dev.conrados.idatt2506.oving3.model.Friend
import dev.conrados.idatt2506.oving3.ui.screens.ListScreen
import dev.conrados.idatt2506.oving3.ui.theme.Oving3Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Oving3Theme {
                ListScreen(
                    onAdd = { startActivity(Intent(this@MainActivity, AddFriendActivity::class.java)) },
                    onEdit = { friend: Friend ->
                        val i = Intent(this@MainActivity, EditFriendActivity::class.java)
                        i.putExtra("friend_id", friend.id)
                        startActivity(i)
                    }
                )
            }
        }
    }
}