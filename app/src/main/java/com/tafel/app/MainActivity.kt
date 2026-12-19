package com.tafel.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tafel.app.data.TafelChat
import com.tafel.app.data.TafelMessage
import com.tafel.app.data.TafelRepository

// Exact cubic bezier curve from Telegram's ActionBarLayout / CubicBezierInterpolator
val TafelSlideEasing = CubicBezierEasing(
    0.19919472913616398f,
    0.010644531250000006f,
    0.27920937042459737f,
    0.91025390625f
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = Color(0xFF517DA2),
                    background = Color.White,
                    surface = Color.White
                )
            ) {
                TafelApp()
            }
        }
    }
}

@Composable
fun TafelApp() {
    val allChats by TafelRepository.chats.collectAsState()
    val messagesMap by TafelRepository.messages.collectAsState()
    var visibleChats by remember(allChats) { mutableStateOf(allChats) }
    var searching by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var activeChat by remember { mutableStateOf<TafelChat?>(null) }

    BackHandler(enabled = activeChat != null || searching) {
        if (activeChat != null) {
            activeChat = null
        } else if (searching) {
            searching = false
            query = ""
            visibleChats = allChats
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.White)) {
        TafelHomeScreen(
            chats = visibleChats,
            searching = searching,
            query = query,
            onToggleSearch = {
                searching = !searching
                if (!searching) {
                    query = ""
                    visibleChats = allChats
                }
            },
            onQueryChange = { q ->
                query = q
                TafelRepository.searchChats(q) { visibleChats = it }
            },
            onOpenChat = { activeChat = it }
        )

        AnimatedVisibility(
            visible = activeChat != null,
            enter = slideInHorizontally(
                initialOffsetX = { it },
                animationSpec = tween(durationMillis = 270, easing = TafelSlideEasing)
            ),
            exit = slideOutHorizontally(
                targetOffsetX = { it },
                animationSpec = tween(durationMillis = 240, easing = TafelSlideEasing)
            )
        ) {
            activeChat?.let { chat ->
                TafelConversationScreen(
                    chat = chat,
                    messages = messagesMap[chat.id].orEmpty(),
                    onBack = { activeChat = null },
                    onSend = { text -> TafelRepository.sendMessage(chat.id, text) }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TafelHomeScreen(
    chats: List<TafelChat>,
    searching: Boolean,
    query: String,
    onToggleSearch: () -> Unit,
    onQueryChange: (String) -> Unit,
    onOpenChat: (TafelChat) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    if (searching) {
                        TextField(
                            value = query,
                            onValueChange = onQueryChange,
                            placeholder = { Text("Search Tafel...", color = Color(0xFFD2E5F5)) },
                            singleLine = true,
                            colors = TextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent
                            )
                        )
                    } else {
                        Text("Tafel", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Color.White)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onToggleSearch) {
                        Icon(
                            painter = painterResource(if (searching) R.drawable.ic_tafel_back else R.drawable.ic_tafel_menu),
                            contentDescription = "Navigation",
                            tint = Color.White
                        )
                    }
                },
                actions = {
                    if (!searching) {
                        IconButton(onClick = onToggleSearch) {
                            Icon(
                                painter = painterResource(R.drawable.ic_tafel_search),
                                contentDescription = "Search",
                                tint = Color.White
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF517DA2))
            )
        }
    ) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding)) {
            items(chats, key = { it.id }) { chat ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenChat(chat) }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(Color(chat.avatarColor)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = chat.title.take(1),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = chat.title,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 16.sp,
                                color = Color(0xFF222222),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Text(text = chat.timestamp, fontSize = 12.sp, color = Color(0xFF8E969E))
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = chat.lastMessage,
                                fontSize = 14.sp,
                                color = Color(0xFF707579),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            if (chat.unreadCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(Color(0xFF4ECC5E))
                                        .padding(horizontal = 7.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = chat.unreadCount.toString(),
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
                HorizontalDivider(modifier = Modifier.padding(start = 78.dp), thickness = 0.5.dp, color = Color(0xFFE6E6E6))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TafelConversationScreen(
    chat: TafelChat,
    messages: List<TafelMessage>,
    onBack: () -> Unit,
    onSend: (String) -> Unit
) {
    var draft by remember { mutableStateOf("") }

    Scaffold(
        containerColor = Color(0xFFD5E2EC),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(chat.title, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = Color.White)
                        Text(chat.username, fontSize = 12.sp, color = Color(0xFFD2E5F5))
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painter = painterResource(R.drawable.ic_tafel_back),
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF517DA2))
            )
        },
        bottomBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = { Text("Message", color = Color(0xFF999999)) },
                    modifier = Modifier.weight(1f),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    )
                )
                IconButton(onClick = {
                    onSend(draft)
                    draft = ""
                }) {
                    Icon(
                        painter = painterResource(R.drawable.ic_tafel_send),
                        contentDescription = "Send",
                        tint = Color(0xFF517DA2)
                    )
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            contentPadding = PaddingValues(vertical = 10.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                TafelCanvasBubble(msg)
            }
        }
    }
}

@Composable
fun TafelCanvasBubble(msg: TafelMessage) {
    val bubbleColor = if (msg.isOutgoing) Color(0xFFEEFFDE) else Color.White

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (msg.isOutgoing) Arrangement.End else Arrangement.Start
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 290.dp)
                .drawWithCache {
                    val radiusPx = 15.dp.toPx()
                    val tailWidth = 6.dp.toPx()
                    val bodyLeft = if (msg.isOutgoing) 0f else tailWidth
                    val bodyWidth = size.width - tailWidth

                    val tailPath = Path().apply {
                        if (msg.isOutgoing) {
                            moveTo(bodyWidth - 4.dp.toPx(), size.height)
                            lineTo(size.width, size.height)
                            lineTo(bodyWidth, size.height - 10.dp.toPx())
                            close()
                        } else {
                            moveTo(tailWidth + 4.dp.toPx(), size.height)
                            lineTo(0f, size.height)
                            lineTo(tailWidth, size.height - 10.dp.toPx())
                            close()
                        }
                    }

                    onDrawBehind {
                        drawRoundRect(
                            color = bubbleColor,
                            topLeft = Offset(bodyLeft, 0f),
                            size = Size(bodyWidth, size.height),
                            cornerRadius = CornerRadius(radiusPx, radiusPx)
                        )
                        drawPath(path = tailPath, color = bubbleColor)
                    }
                }
                .padding(
                    start = if (msg.isOutgoing) 12.dp else 18.dp,
                    end = if (msg.isOutgoing) 18.dp else 12.dp,
                    top = 7.dp,
                    bottom = 7.dp
                )
        ) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = msg.text,
                    fontSize = 15.sp,
                    color = Color(0xFF111111),
                    modifier = Modifier.weight(1f, fill = false)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = msg.time,
                    fontSize = 11.sp,
                    color = if (msg.isOutgoing) Color(0xFF4FAE4E) else Color(0xFF8E969E)
                )
                if (msg.isOutgoing) {
                    Spacer(modifier = Modifier.width(3.dp))
                    Icon(
                        painter = painterResource(R.drawable.ic_tafel_checks),
                        contentDescription = null,
                        tint = Color(0xFF4FAE4E),
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}
