package app.ryzik.chat.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance

/** Neutral reading surfaces and WCAG AA text pairs, including custom/seasonal seeds. */
internal fun ColorScheme.materialReadingScheme(dark: Boolean): ColorScheme {
    fun readable(background: Color, candidate: Color): Color {
        fun contrast(foreground: Color): Float {
            val a = foreground.luminance()
            val b = background.luminance()
            return (maxOf(a, b) + 0.05f) / (minOf(a, b) + 0.05f)
        }
        if (contrast(candidate) >= 4.5f) return candidate
        return if (contrast(Color.Black) >= contrast(Color.White)) Color.Black else Color.White
    }
    val neutral = if (dark) Color(0xFF141316) else Color(0xFFFCF9F7)
    val ink = if (dark) Color(0xFFE8E1E0) else Color(0xFF211A17)
    val accent = if (dark) lerp(primary, Color.White, 0.08f) else lerp(primary, Color.Black, 0.22f)
    return copy(
        primary = accent, onPrimary = readable(accent, onPrimary),
        onPrimaryContainer = readable(primaryContainer, onPrimaryContainer),
        onSecondary = readable(secondary, onSecondary),
        onSecondaryContainer = readable(secondaryContainer, onSecondaryContainer),
        onTertiary = readable(tertiary, onTertiary),
        onTertiaryContainer = readable(tertiaryContainer, onTertiaryContainer),
        background = neutral, onBackground = ink, surface = neutral, onSurface = ink,
        surfaceContainerLowest = if (dark) Color(0xFF0F0E11) else Color.White,
        surfaceContainerLow = if (dark) Color(0xFF1C1B1E) else Color(0xFFF6F1EE),
        surfaceContainer = if (dark) Color(0xFF222124) else Color(0xFFF0EBE7),
        surfaceContainerHigh = if (dark) Color(0xFF2C2A2E) else Color(0xFFEAE4E0),
        surfaceContainerHighest = if (dark) Color(0xFF373438) else Color(0xFFE4DDD8),
        surfaceVariant = if (dark) Color(0xFF373438) else Color(0xFFE4DDD8),
        onSurfaceVariant = if (dark) Color(0xFFCAC2BE) else Color(0xFF514740),
        outline = if (dark) Color(0xFF958C87) else Color(0xFF7E736C),
        outlineVariant = if (dark) Color(0xFF49434A) else Color(0xFFD5CCC5),
    )
}
