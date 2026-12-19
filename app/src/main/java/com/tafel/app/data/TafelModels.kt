package com.tafel.app.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class StoryItem(val id: String, val name: String, val color: Long, val hasUnseen: Boolean, val previewText: String)
data class ChatDialog(
    val id: String, val name: String, val handle: String, val lastMsg: String,
    val time: String, val unread: Int, val color: Long, val pinned: Boolean = false, val archived: Boolean = false
)

object TafelHomeStore {
    val stories = listOf(
        StoryItem("s0", "My Story", 0xFF2AABEE, false, "Tap + to post a story on your independent backend"),
        StoryItem("s1", "Design", 0xFF34C759, true, "60/120fps CubicBezier story expansion active"),
        StoryItem("s2", "Backend", 0xFFFF9500, true, "Supabase Realtime WebSocket connected"),
        StoryItem("s3", "Core", 0xFFAF52DE, true, "Zero-framedrop Canvas bubble engine"),
        StoryItem("s4", "Updates", 0xFF5856D6, false, "Tafel v1.0 multi-language build")
    )

    private val _dialogs = MutableStateFlow(listOf(
        ChatDialog("1", "Saved Messages", "@self", "Pinned notes & architecture specs", "10:30 PM", 0, 0xFF2AABEE, pinned = true),
        ChatDialog("2", "Tafel Engineering", "@tafel_core", "Swipe left on any chat to archive", "10:18 PM", 3, 0xFF54A9EB, pinned = true),
        ChatDialog("3", "Supabase Sync", "@db_worker", "Realtime listener ready on custom server", "9:45 PM", 1, 0xFF34C759),
        ChatDialog("4", "Design System", "@ui_canvas", "Telegram Bezier curves + XML vectors", "8:12 PM", 0, 0xFFFF9500),
        ChatDialog("5", "Releases", "@tafel_apk", "Cached GitHub Actions build green", "Yesterday", 0, 0xFFAF52DE)
    ))
    val dialogs = _dialogs.asStateFlow()

    fun toggleArchive(id: String) {
        _dialogs.update { list -> list.map { if (it.id == id) it.copy(archived = !it.archived) else it } }
    }
}
