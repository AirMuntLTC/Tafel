package com.tafel.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tafel.app.R
import com.tafel.app.data.TafelDialog
import com.tafel.app.data.TafelMsg
import com.tafel.app.ui.theme.TafelColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TafelChatView(
    dialog: TafelDialog,
    messages: List<TafelMsg>,
    onBack: () -> Unit,
    onSend: (String) -> Unit
) {
    var draft by remember { mutableStateOf("") }

    Scaffold(
        containerColor = TafelColors.ChatWallpaper,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(dialog.displayName, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = Color.White)
                        Text(dialog.username, fontSize = 12.sp, color = Color(0xFFD2E5F5))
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
                colors = TopAppBarDefaults.topAppBarColors(containerColor = TafelColors.ActionBarBlue)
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
                        tint = TafelColors.ActionBarBlue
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
