package com.mandazo.kryptonx.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight

val BgColor = Color(0xFF0A0D12)
val PanelColor = Color(0xFF12161F)
val ElevatedColor = Color(0xFF171D29)
val BorderColor = Color(0xFF232B3A)
val TextColor = Color(0xFFE7ECF3)
val TextDim = Color(0xFF8592A6)
val Cyan = Color(0xFF00D9C0)
val CyanDim = Color(0xFF0A5F55)
val Amber = Color(0xFFFF8A3D)
val Green = Color(0xFF3ECF8E)
val Red = Color(0xFFFF5C5C)

private val KryptonColorScheme = darkColorScheme(
    background = BgColor,
    surface = PanelColor,
    primary = Cyan,
    secondary = Amber,
    error = Red,
    onBackground = TextColor,
    onSurface = TextColor,
    onPrimary = Color(0xFF04140F)
)

@Composable
fun KryptonXTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = KryptonColorScheme,
        typography = MaterialTheme.typography,
        content = content
    )
}
