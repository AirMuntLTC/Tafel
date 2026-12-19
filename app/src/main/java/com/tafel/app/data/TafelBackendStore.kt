package com.tafel.app.data

import com.tafel.app.nativecore.TafelDispatchEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class TafelDialog(
    val id: String,
    val displayName: String,
    val username: String,
    val preview: String,
    val time: String,
    val unread: Int,
    val badgeColor: Long
)

data class TafelMsg(
    val id: String,
    val dialogId: String,
    val body: String,
    val time: String,
    val outgoing: Boolean
)

object TafelBackendStore {
    private val _dialogs = MutableStateFlow(
        listOf(
            TafelDialog("1", "Saved Messages", "@tafel_cloud", "All XML vectors, animations & Canvas bubbles active", "10:23 PM", 0, 0xFF2AABEE),
            TafelDialog("2", "Tafel Architecture", "@tafel_core", "Kotlin + Java (me.vkryl) + C++ NDK JNI", "10:15 PM", 2, 0xFF54A9EB),
            TafelDialog("3", "Independent Backend", "@custom_db", "100% isolated from Telegram servers", "9:40 PM", 0, 0xFF34C759)
        )
    )
    val dialogs: StateFlow<List<TafelDialog>> = _dialogs.asStateFlow()

    private val _messages = MutableStateFlow(
        mapOf(
            "1" to listOf(
                TafelMsg("m1", "1", "Tafel uses Telegram's exact animation curves and hardware-cached Canvas bubbles.", "10:22 PM", false),
                TafelMsg("m2", "1", "Connected exclusively to your own backend.", "10:23 PM", true)
            ),
            "2" to listOf(
                TafelMsg("m3", "2", "C++ native engine runs search and indexing on a background HandlerThread.", "10:15 PM", false)
            ),
            "3" to listOf(
                TafelMsg("m4", "3", "Connect your Supabase Realtime or WebSocket stream directly here.", "9:40 PM", false)
            )
        )
    )
    val messages: StateFlow<Map<String, List<TafelMsg>>> = _messages.asStateFlow()

    fun filterDialogs(query: String, onDone: (List<TafelDialog>) -> Unit) {
        val snapshot = _dialogs.value
        TafelDispatchEngine.postWorker {
            val matches = if (query.isBlank()) {
                snapshot
            } else {
                snapshot.filter {
                    TafelDispatchEngine.nativeMatch(it.displayName, query) ||
                    TafelDispatchEngine.nativeMatch(it.username, query) ||
                    TafelDispatchEngine.nativeMatch(it.preview, query)
                }
            }
            TafelDispatchEngine.postUI { onDone(matches) }
        }
    }

    fun postMessage(dialogId: String, text: String) {
        if (text.isBlank()) return
        val clean = text.trim()
        val item = TafelMsg(System.nanoTime().toString(), dialogId, clean, "Now", true)
        _messages.update { map ->
            map + (dialogId to (map[dialogId].orEmpty() + item))
        }
        _dialogs.update { list ->
            list.map { if (it.id == dialogId) it.copy(preview = clean, time = "Now", unread = 0) else it }
        }
    }
}
