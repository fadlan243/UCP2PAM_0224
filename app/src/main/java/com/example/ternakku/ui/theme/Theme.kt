package com.example.ternakku.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val NeuColorScheme = lightColorScheme(
    primary = Green,
    onPrimary = Color.White,
    secondary = Blue,
    onSecondary = Color.White,
    background = Bg,
    onBackground = TextMain,
    surface = Bg,
    onSurface = TextMain,
    surfaceVariant = FieldBlue,
    onSurfaceVariant = TextSub,
    error = Red,
    onError = Color.White
)

@Suppress("UNUSED_PARAMETER")
@Composable
fun TernakKuTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = NeuColorScheme,
        typography = Typography,
        content = content
    )
}