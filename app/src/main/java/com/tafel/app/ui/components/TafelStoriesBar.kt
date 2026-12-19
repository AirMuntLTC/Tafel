package com.tafel.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tafel.app.data.StoryItem
import com.tafel.app.ui.theme.TafelBezierEasing
import kotlinx.coroutines.delay

@Composable
fun TafelStoriesStrip(
    stories: List<StoryItem>,
    expanded: Boolean,
    onOpenStory: (StoryItem) -> Unit
) {
    val heightScale by animateFloatAsState(
        targetValue = if (expanded) 1f else 0f,
        animationSpec = tween(durationMillis = 280, easing = TafelBezierEasing),
        label = "storyExpand"
    )

    if (heightScale > 0.01f) {
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .height((88 * heightScale).dp)
                .background(Color(0xFF517DA2)),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(stories, key = { it.id }) { story ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.width(62.dp).clickable { onOpenStory(story) }
                ) {
                    val ringBrush = if (story.hasUnseen) {
                        Brush.linearGradient(listOf(Color(0xFF34C759), Color(0xFF2AABEE)))
                    } else {
                        Brush.linearGradient(listOf(Color(0x88FFFFFF), Color(0x88FFFFFF)))
                    }
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .border(2.dp, ringBrush, CircleShape)
                            .padding(3.dp)
                            .clip(CircleShape)
                            .background(Color(story.color)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(story.name.take(1), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = story.name,
                        color = Color.White,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun TafelStoryViewerOverlay(story: StoryItem?, onClose: () -> Unit) {
    AnimatedVisibility(visible = story != null, enter = fadeIn(tween(200)), exit = fadeOut(tween(200))) {
        story?.let { item ->
            var progress by remember(item.id) { mutableFloatStateOf(0f) }
            LaunchedEffect(item.id) {
                while (progress < 1f) {
                    delay(30)
                    progress += 0.01f
                }
                onClose()
            }
            Box(
                modifier = Modifier.fillMaxSize().background(Color(0xFF101820)).clickable { onClose() }.padding(16.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth().statusBarsPadding()) {
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth().height(3.dp),
                        color = Color.White,
                        trackColor = Color(0x44FFFFFF)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(item.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
                Text(
                    text = item.previewText,
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.align(Alignment.Center).padding(24.dp)
                )
            }
        }
    }
}
