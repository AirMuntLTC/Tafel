package com.tafel.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tafel.app.R
import com.tafel.app.data.ChatDialog
import com.tafel.app.ui.theme.TafelBezierEasing
import com.tafel.app.ui.theme.TafelColors
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun TafelSwipeDialogRow(
    dialog: ChatDialog,
    onOpen: (ChatDialog) -> Unit,
    onSwipeArchive: (ChatDialog) -> Unit
) {
    val offsetX = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    Box(modifier = Modifier.fillMaxWidth().background(Color(0xFF4B91C6))) {
        Row(
            modifier = Modifier.matchParentSize().padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(painterResource(R.drawable.ic_swipe_archive), contentDescription = "Archive", tint = Color.White)
            Spacer(modifier = Modifier.width(6.dp))
            Text(if (dialog.archived) "Unarchive" else "Archive", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }

        Column(
            modifier = Modifier
                .offset { IntOffset(offsetX.value.roundToInt(), 0) }
                .fillMaxWidth()
                .background(if (dialog.pinned) Color(0xFFF8FAFC) else Color.White)
                .pointerInput(dialog.id) {
                    detectHorizontalDragGestures(
                        onHorizontalDrag = { _, dragAmount ->
                            scope.launch {
                                val next = (offsetX.value + dragAmount).coerceIn(-260f, 0f)
                                offsetX.snapTo(next)
                            }
                        },
                        onDragEnd = {
                            scope.launch {
                                if (offsetX.value < -170f) onSwipeArchive(dialog)
                                offsetX.animateTo(0f, tween(240, easing = TafelBezierEasing))
                            }
                        }
                    )
                }
                .clickable { onOpen(dialog) }
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(52.dp).clip(CircleShape).background(Color(dialog.color)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(dialog.name.take(1), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = dialog.name,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = TafelColors.TitlePrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text(dialog.time, fontSize = 12.sp, color = TafelColors.HandleSecondary)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = dialog.lastMsg,
                            fontSize = 14.sp,
                            color = TafelColors.HandleSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        if (dialog.unread > 0) {
                            Box(
                                modifier = Modifier.clip(CircleShape).background(TafelColors.UnreadBadgeGreen).padding(horizontal = 7.dp, vertical = 2.dp)
                            ) {
                                Text(dialog.unread.toString(), color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        } else if (dialog.pinned) {
                            Icon(painterResource(R.drawable.ic_pin), contentDescription = "Pinned", modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
            HorizontalDivider(modifier = Modifier.padding(start = 78.dp), thickness = 0.5.dp, color = Color(0xFFE6E6E6))
        }
    }
}
