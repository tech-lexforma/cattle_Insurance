package com.example.cattleinsurance.ui.extendedagent

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val CreamBackground = Color(0xFFFFFBF0)
val DarkNavyText = Color(0xFF1A2B4C)
val TaupeLabel = Color(0xFF8C7365)
val HeaderBrown = Color(0xFF4A2E1B)
val RustOrange = Color(0xFFC85A32)
val LightPeach = Color(0xFFFDE8E0)
val AssignedBlue = Color(0xFF0072BC)
val InProgressOrange = Color(0xFFD97706)
val CompletedGreenBg = Color(0xFFE8F5E9)
val CompletedGreenText = Color(0xFF16A34A)
val CardBorderColor = Color(0xFFEFEBE4)
val SurfaceWhite = Color(0xFFFFFFFF)
val BadgeYellowBg = Color(0xFFFEF3C7)

private val LightColorScheme = lightColorScheme(
    primary = RustOrange,
    onPrimary = Color.White,
    secondary = AssignedBlue,
    background = CreamBackground,
    surface = SurfaceWhite,
    onBackground = DarkNavyText,
    onSurface = DarkNavyText
)

@Composable
fun ExtendedAgentTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        content = content
    )
}
