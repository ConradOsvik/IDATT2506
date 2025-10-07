package dev.conrados.idatt2506.oving3.repository

import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import dev.conrados.idatt2506.oving3.model.Friend
import java.util.UUID

object FriendRepository {
    private val friends = mutableStateListOf<Friend>()
    private val version = mutableIntStateOf(0)

    fun list(): List<Friend> = friends

    fun version(): Int = version.intValue

    fun add(name: String, birthDate: String): Friend {
        val friend = Friend(id = UUID.randomUUID().toString(), name = name.trim(), birthDate = birthDate.trim())
        friends.add(friend)
        version.intValue++
        return friend
    }

    fun update(id: String, name: String, birthDate: String): Boolean {
        val index = friends.indexOfFirst { it.id == id }
        if (index == -1) return false
        val updated = friends[index].copy(name = name.trim(), birthDate = birthDate.trim())
        friends[index] = updated
        version.intValue++
        return true
    }

    fun get(id: String): Friend? = friends.firstOrNull { it.id == id }
}
