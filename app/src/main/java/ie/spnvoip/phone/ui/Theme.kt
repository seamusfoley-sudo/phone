package ie.spnvoip.phone.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// SPN brand palette
val Brand = Color(0xFF1F6FE5)      // primary blue: call button, Dial tab, Sign in
val BrandDark = Color(0xFF1557C0)
val Navy = Color(0xFF0F2D5E)       // in-call screen
val CallGreen = Color(0xFF1E9E57)
val HangRed = Color(0xFFE5484D)
val Amber = Color(0xFFE09A00)

// Status pills
val OkBg = Color(0xFFDDF3E6); val OkFg = Color(0xFF1E8E4B)
val WarnBg = Color(0xFFFDF0D5); val WarnFg = Color(0xFF9A6A00)
val BadBg = Color(0xFFFBE1E1); val BadFg = Color(0xFFB42318)

private val Light = lightColorScheme(
    primary = Brand,
    onPrimary = Color.White,
    secondaryContainer = Color(0xFFE3EDFC),
    onSecondaryContainer = BrandDark,
    background = Color.White,
    surface = Color.White,
    surfaceVariant = Color(0xFFF4F5F7),     // header + bottom bar
    onSurface = Color(0xFF1B1F24),
    onSurfaceVariant = Color(0xFF6B7280),
    outlineVariant = Color(0xFFE5E7EB),
)

private val Dark = darkColorScheme(
    primary = Color(0xFF5B9BFF),
    onPrimary = Color(0xFF071A33),
    secondaryContainer = Color(0xFF1B3358),
    onSecondaryContainer = Color(0xFFDCE8FA),
    background = Color(0xFF0F1115),
    surface = Color(0xFF0F1115),
    surfaceVariant = Color(0xFF1A1D23),
    onSurface = Color(0xFFE8EAED),
    onSurfaceVariant = Color(0xFF9AA1AC),
    outlineVariant = Color(0xFF2A2F37),
)

@Composable
fun SpnvoipTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (isSystemInDarkTheme()) Dark else Light, content = content)
}
