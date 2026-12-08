package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class IDChatExtendedColors(
    val isDark: Boolean = true,
    val bgPrimary: Color = BgPrimary,
    val bgSurface: Color = BgSurface,
    val bgElevated: Color = BgElevated,
    val bgSearch: Color = BgSearch,
    val bubbleSent: Color = BubbleSent,
    val bubbleReceived: Color = BubbleReceived,
    val accentBright: Color = AccentBright,
    val accentTeal: Color = AccentTeal,
    val textPrimary: Color = TextPrimary,
    val textSecondary: Color = TextSecondary,
    val readReceiptBlue: Color = ReadReceiptBlue,
    val divider: Color = DividerDark,
    val callEndRed: Color = CallEndRed
)

val LocalIDChatColors = staticCompositionLocalOf { IDChatExtendedColors() }

private val IDChatDarkColorScheme = darkColorScheme(
    primary = AccentTeal,
    onPrimary = Color.White,
    primaryContainer = BubbleSent,
    onPrimaryContainer = TextPrimary,
    secondary = AccentBright,
    onSecondary = BgPrimary,
    secondaryContainer = BubbleReceived,
    onSecondaryContainer = TextPrimary,
    tertiary = ReadReceiptBlue,
    background = BgPrimary,
    onBackground = TextPrimary,
    surface = BgSurface,
    onSurface = TextPrimary,
    surfaceVariant = BgElevated,
    onSurfaceVariant = TextSecondary,
    outline = DividerDark,
    error = CallEndRed
)

private val IDChatLightColorScheme = lightColorScheme(
    primary = AccentTeal,
    onPrimary = Color.White,
    primaryContainer = LightBubbleSent,
    onPrimaryContainer = LightTextPrimary,
    secondary = AccentBright,
    onSecondary = Color.White,
    secondaryContainer = LightBubbleReceived,
    onSecondaryContainer = LightTextPrimary,
    tertiary = ReadReceiptBlue,
    background = LightBgPrimary,
    onBackground = LightTextPrimary,
    surface = LightBgSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightBgElevated,
    onSurfaceVariant = LightTextSecondary,
    outline = LightDivider,
    error = CallEndRed
)

@Composable
fun IDChatTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val extended = if (darkTheme) {
        IDChatExtendedColors(isDark = true)
    } else {
        IDChatExtendedColors(
            isDark = false,
            bgPrimary = LightBgPrimary,
            bgSurface = LightBgSurface,
            bgElevated = LightBgElevated,
            bgSearch = LightBgElevated,
            bubbleSent = LightBubbleSent,
            bubbleReceived = LightBubbleReceived,
            accentBright = AccentBright,
            accentTeal = AccentTeal,
            textPrimary = LightTextPrimary,
            textSecondary = LightTextSecondary,
            readReceiptBlue = ReadReceiptBlue,
            divider = LightDivider,
            callEndRed = CallEndRed
        )
    }

    CompositionLocalProvider(LocalIDChatColors provides extended) {
        MaterialTheme(
            colorScheme = if (darkTheme) IDChatDarkColorScheme else IDChatLightColorScheme,
            typography = Typography,
            content = content
        )
    }
}
