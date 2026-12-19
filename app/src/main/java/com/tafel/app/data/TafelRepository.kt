package com.tafel.app.data

import com.tafel.app.nativecore.TafelDispatchEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class TafelChat(
    val id: String,
    val title: String,
    val username: String,
    val lastMessage: String,
    val timestamp: String,
    val unreadCount: Int,
    val avatarColor: Long
)

data class TafelMessage(
    val id: String,
    val chatId: String,
    val text: String,
    val time: String,
    val isOutgoing: Boolean
)

/**
 * Tafel Independent Backend Store.
 * Connect your Supabase Realtime, PostgreSQL, or WebSocket client here.
 */
object TafelRepository {
    private val _chats = MutableStateFlow(
        listOf(
            TafelChat("1", "Saved Messages", "@tafel_self", "Zero-framedrop Canvas bubbles + me.vkryl engine", "10:15 PM", 0, 0xFF2AABEE),
            TafelChat("2", "Tafel Core Team", "@tafel_dev", "Multi-language Kotlin + Java + C++ NDK active", "9:58 PM", 2, 0xFF54A9EB),
            TafelChat("3", "Supabase Sync", "@backend_node", "100% isolated from Telegram servers", "8:40 PM", 0, 0xFF34C759)
        )
    )
    val chats: StateFlow<List<TafelChat>> = _chats.asStateFlow()

    private val _messages = MutableStateFlow(
        mapOf(
            "1" to listOf(
                TafelMessage("m1", "1", "Welcome to Tafel — powered by Telegram's animation physics and custom Canvas rendering.", "10:14 PM", false),
                TafelMessage("m2", "1", "Disconnected from Telegram servers. Ready for your own database.", "10:15 PM", true)
            ),
            "2" to listOf(
                TafelMessage("m3", "2", "C++ JNI worker thread handles filtering off the UI thread.", "9:58 PM", false)
            ),
            "3" to listOf(
                TafelMessage("m4", "3", "Wire your Supabase or WebSocket events directly into TafelRepository.", "8:40 PM", false)
            )
        )
    )
    val messages: StateFlow<Map<String, List<TafelMessage>>> = _messages.asStateFlow()

    fun searchChats(query: String, callback: (List<TafelChat>) -> Unit) {
        val current = _chats.value
        TafelDispatchEngine.postWorker {
            val result = if (query.isBlank()) {
                current
            } else {
                current.filter {
                    TafelDispatchEngine.nativeTextMatch(it.title, query) ||
                    TafelDispatchEngine.nativeTextMatch(it.lastMessage, query)
                }
            }
            TafelDispatchEngine.postUI { callback(result) }
        }
    }

    fun sendMessage(chatId: String, text: String) {
        if (text.isBlank()) return
        val clean = text.trim()
        val msg = TafelMessage(System.nanoTime().toString(), chatId, clean, "Now", true)
        _messages.update { map ->
            map + (chatId to (map[chatId].orEmpty() + msg))
        }
        _chats.update { list ->
            list.map { if (it.id == chatId) it.copy(lastMessage = clean, timestamp = "Now", unreadCount = 0) else it }
        }
    }
}
