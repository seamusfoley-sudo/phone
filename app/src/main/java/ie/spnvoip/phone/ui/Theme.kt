package ie.spnvoip.phone.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// SPN brand palette
val Navy = Color(0xFF0B2545)       // header, call screen
val NavyDeep = Color(0xFF071A33)
val Brand = Color(0xFF1E6FD9)      // accent blue
val CallGreen = Color(0xFF22A55B)
val HangRed = Color(0xFFE5484D)
val Amber = Color(0xFFF2A900)

private val Light = lightColorScheme(
    primary = Brand,
    onPrimary = Color.White,
    secondaryContainer = Color(0xFFDCE8FA),
    onSecondaryContainer = Navy,
    background = Color(0xFFF4F6FA),
    surface = Color.White,
    surfaceVariant = Color(0xFFEDF1F7),
    onSurfaceVariant = Color(0xFF5B6678),
    outlineVariant = Color(0xFFDDE3EC),
)

private val Dark = darkColorScheme(
    primary = Color(0xFF6EA8FF),
    onPrimary = NavyDeep,
    secondaryContainer = Color(0xFF1B3358),
    onSecondaryContainer = Color(0xFFDCE8FA),
    background = Color(0xFF0D1420),
    surface = Color(0xFF131C2B),
    surfaceVariant = Color(0xFF1C2638),
    onSurfaceVariant = Color(0xFF9AA6BA),
    outlineVariant = Color(0xFF2A364A),
)

@Composable
fun SpnvoipTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (isSystemInDarkTheme()) Dark else Light, content = content)
}
