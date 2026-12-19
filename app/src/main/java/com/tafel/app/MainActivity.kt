package com.tafel.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tafel.app.data.*
import com.tafel.app.ui.components.*
import com.tafel.app.ui.theme.TafelBezierEasing
import com.tafel.app.ui.theme.TafelColors

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Thread.setDefaultUncaughtExceptionHandler { _, throwable ->
            val stack = android.util.Log.getStackTraceString(throwable)
            runOnUiThread {
                val tv = android.widget.TextView(this).apply {
                    text = "TAFEL CRASH LOG:\n\n$stack"
                    textSize = 12f
                    setPadding(32, 64, 32, 32)
                    setTextIsSelectable(true)
                }
                val scroll = android.widget.ScrollView(this).apply { addView(tv) }
                setContentView(scroll)
            }
        }
        setContent {
            MaterialTheme(colorScheme = lightColorScheme(primary = TafelColors.ActionBarBlue, background = Color.White)) {
                TafelHomeApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TafelHomeApp() {
    val dialogs by TafelHomeStore.dialogs.collectAsState()
    val messagesMap by TafelBackendStore.messages.collectAsState()
    var navIndex by remember { mutableIntStateOf(0) }
    var folderTab by remember { mutableIntStateOf(0) }
    var storiesExpanded by remember { mutableStateOf(true) }
    var activeStory by remember { mutableStateOf<StoryItem?>(null) }
    var openChat by remember { mutableStateOf<ChatDialog?>(null) }
    var showArchived by remember { mutableStateOf(false) }

    BackHandler(enabled = openChat != null || activeStory != null || showArchived) {
        when {
            activeStory != null -> activeStory = null
            openChat != null -> openChat = null
            showArchived -> showArchived = false
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            topBar = {
                Column(modifier = Modifier.background(TafelColors.ActionBarBlue)) {
                    TopAppBar(
                        title = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.clickable { storiesExpanded = !storiesExpanded }
                            ) {
                                Text(if (showArchived) "Archived Chats" else "Tafel", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Color.White)
                                Spacer(modifier = Modifier.width(8.dp))
                                if (navIndex == 0 && !showArchived) {
                                    Text(if (storiesExpanded) "▲ Stories" else "▼ Stories", fontSize = 12.sp, color = Color(0xFFD2E5F5))
                                }
                            }
                        },
                        navigationIcon = {
                            IconButton(onClick = { if (showArchived) showArchived = false else storiesExpanded = !storiesExpanded }) {
                                Icon(painterResource(if (showArchived) R.drawable.ic_tafel_back else R.drawable.ic_tafel_menu), contentDescription = "Menu", tint = Color.White)
                            }
                        },
                        actions = {
                            IconButton(onClick = { showArchived = !showArchived }) {
                                Icon(painterResource(R.drawable.ic_swipe_archive), contentDescription = "Archive", tint = Color.White)
                            }
                            IconButton(onClick = {}) {
                                Icon(painterResource(R.drawable.ic_tafel_search), contentDescription = "Search", tint = Color.White)
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = TafelColors.ActionBarBlue)
                    )
                    if (navIndex == 0 && !showArchived) {
                        TafelStoriesStrip(stories = TafelHomeStore.stories, expanded = storiesExpanded, onOpenStory = { activeStory = it })
                        val folders = listOf("All Chats", "Personal", "Channels")
                        TabRow(
                            selectedTabIndex = folderTab,
                            containerColor = TafelColors.ActionBarBlue,
                            contentColor = Color.White,
                            indicator = { pos -> TabRowDefaults.SecondaryIndicator(Modifier.tabIndicatorOffset(pos[folderTab]), height = 3.dp, color = Color.White) }
                        ) {
                            folders.forEachIndexed { i, label ->
                                Tab(selected = folderTab == i, onClick = { folderTab = i }, text = { Text(label, fontWeight = FontWeight.SemiBold, fontSize = 13.sp) })
                            }
                        }
                    }
                }
            },
            floatingActionButton = {
                if (navIndex == 0) {
                    FloatingActionButton(
                        onClick = { openChat = dialogs.firstOrNull() },
                        shape = CircleShape,
                        containerColor = Color(0xFF54A9EB),
                        contentColor = Color.White
                    ) {
                        Icon(painterResource(R.drawable.ic_fab_pencil), contentDescription = "New Message")
                    }
                }
            },
            bottomBar = {
                val navItems = listOf(
                    Triple("Chats", R.drawable.ic_nav_chats, 0),
                    Triple("Calls", R.drawable.ic_nav_calls, 1),
                    Triple("Inbox", R.drawable.ic_tafel_inbox, 2),
                    Triple("Settings", R.drawable.ic_nav_settings, 3)
                )
                NavigationBar(containerColor = Color.White, tonalElevation = 4.dp) {
                    navItems.forEach { (label, iconRes, idx) ->
                        val selected = navIndex == idx
                        NavigationBarItem(
                            selected = selected,
                            onClick = { navIndex = idx },
                            icon = { Icon(painterResource(iconRes), contentDescription = label, tint = if (selected) TafelColors.ActionBarBlue else TafelColors.HandleSecondary) },
                            label = { Text(label, fontSize = 11.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal, color = if (selected) TafelColors.ActionBarBlue else TafelColors.HandleSecondary) }
                        )
                    }
                }
            }
        ) { padding ->
            if (navIndex == 0) {
                val visible = dialogs.filter { it.archived == showArchived }
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(padding).pointerInput(Unit) {
                        detectVerticalDragGestures { _, drag ->
                            if (drag > 25f) storiesExpanded = true
                            else if (drag < -25f) storiesExpanded = false
                        }
                    }
                ) {
                    items(visible, key = { it.id }) { dlg ->
                        TafelSwipeDialogRow(
                            dialog = dlg,
                            onOpen = { openChat = it },
                            onSwipeArchive = { TafelHomeStore.toggleArchive(it.id) }
                        )
                    }
                }
            } else {
                val titles = listOf("Chats", "Recent Calls", "Inbox", "Tafel Settings")
                Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    Text(titles[navIndex], fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TafelColors.TitlePrimary)
                }
            }
        }

        AnimatedVisibility(
            visible = openChat != null,
            enter = slideInHorizontally(initialOffsetX = { it }, animationSpec = tween(270, easing = TafelBezierEasing)),
            exit = slideOutHorizontally(targetOffsetX = { it }, animationSpec = tween(240, easing = TafelBezierEasing))
        ) {
            openChat?.let { dlg ->
                TafelChatView(
                    dialog = TafelDialog(dlg.id, dlg.name, dlg.handle, dlg.lastMsg, dlg.time, dlg.unread, dlg.color),
                    messages = messagesMap[dlg.id].orEmpty(),
                    onBack = { openChat = null },
                    onSend = { text -> TafelBackendStore.postMessage(dlg.id, text) }
                )
            }
        }

        TafelStoryViewerOverlay(story = activeStory, onClose = { activeStory = null })
    }
}
