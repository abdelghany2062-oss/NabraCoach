package com.nabracoach.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val BgDark = Color(0xFF0B1220)
val SurfaceDark = Color(0xFF131C2E)
val SurfaceVariantDark = Color(0xFF1E293B)
val CardBorder = Color(0xFF28354D)

val PrimaryTeal = Color(0xFF14B8A6)
val PrimaryTealDark = Color(0xFF0D9488)
val AccentIndigo = Color(0xFF818CF8)
val AccentAmber = Color(0xFFF59E0B)
val AccentRose = Color(0xFFFB7185)
val AccentEmerald = Color(0xFF34D399)

val TextPrimary = Color(0xFFF8FAFC)
val TextSecondary = Color(0xFF94A3B8)
val TextMuted = Color(0xFF64748B)

private val NabraColorScheme = darkColorScheme(
    primary = PrimaryTeal,
    onPrimary = Color(0xFF042F2E),
    primaryContainer = Color(0xFF134E4A),
    onPrimaryContainer = Color(0xFF99F6E4),
    secondary = AccentIndigo,
    onSecondary = Color(0xFF1E1B4B),
    secondaryContainer = Color(0xFF312E81),
    onSecondaryContainer = Color(0xFFE0E7FF),
    tertiary = AccentAmber,
    onTertiary = Color(0xFF451A03),
    background = BgDark,
    onBackground = TextPrimary,
    surface = SurfaceDark,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = TextSecondary,
    outline = CardBorder
)

@Composable
fun NabraCoachTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = NabraColorScheme,
        content = content
    )
}
