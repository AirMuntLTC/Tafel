package com.tafel.app.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.ui.graphics.Color

// Telegram ActionBarLayout CubicBezier physics
val TafelBezierEasing = CubicBezierEasing(
    0.19919472913616398f,
    0.010644531250000006f,
    0.27920937042459737f,
    0.91025390625f
)

object TafelColors {
    val ActionBarBlue = Color(0xFF517DA2)
    val ChatWallpaper = Color(0xFFD5E2EC)
    val OutgoingBubble = Color(0xFFEEFFDE)
    val IncomingBubble = Color(0xFFFFFFFF)
    val TitlePrimary = Color(0xFF0F1419)
    val HandleSecondary = Color(0xFF536471)
    val UnreadBadgeGreen = Color(0xFF4ECC5E)
    val CheckmarkGreen = Color(0xFF4FAE4E)
}
