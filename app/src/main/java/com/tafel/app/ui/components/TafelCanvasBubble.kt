package com.tafel.app.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tafel.app.R
import com.tafel.app.data.TafelMsg
import com.tafel.app.ui.theme.TafelColors

@Composable
fun TafelCanvasBubble(msg: TafelMsg) {
    val bg = if (msg.outgoing) TafelColors.OutgoingBubble else TafelColors.IncomingBubble

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (msg.outgoing) Arrangement.End else Arrangement.Start
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 290.dp)
                .drawWithCache {
                    val radius = 15.dp.toPx()
                    val tailW = 6.dp.toPx()
                    val leftOffset = if (msg.outgoing) 0f else tailW
                    val bubbleW = size.width - tailW

                    val tailPath = Path().apply {
                        if (msg.outgoing) {
                            moveTo(bubbleW - 4.dp.toPx(), size.height)
                            lineTo(size.width, size.height)
                            lineTo(bubbleW, size.height - 10.dp.toPx())
                            close()
                        } else {
                            moveTo(tailW + 4.dp.toPx(), size.height)
                            lineTo(0f, size.height)
                            lineTo(tailW, size.height - 10.dp.toPx())
                            close()
                        }
                    }

                    onDrawBehind {
                        drawRoundRect(
                            color = bg,
                            topLeft = Offset(leftOffset, 0f),
                            size = Size(bubbleW, size.height),
                            cornerRadius = CornerRadius(radius, radius)
                        )
                        drawPath(path = tailPath, color = bg)
                    }
                }
                .padding(
                    start = if (msg.outgoing) 12.dp else 18.dp,
                    end = if (msg.outgoing) 18.dp else 12.dp,
                    top = 7.dp,
                    bottom = 7.dp
                )
        ) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = msg.body,
                    fontSize = 15.sp,
                    color = TafelColors.TitlePrimary,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = msg.time,
                    fontSize = 11.sp,
                    color = if (msg.outgoing) TafelColors.CheckmarkGreen else TafelColors.HandleSecondary
                )
                if (msg.outgoing) {
                    Spacer(modifier = Modifier.width(3.dp))
                    Icon(
                        painter = painterResource(R.drawable.ic_tafel_checks),
                        contentDescription = null,
                        tint = TafelColors.CheckmarkGreen,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}
