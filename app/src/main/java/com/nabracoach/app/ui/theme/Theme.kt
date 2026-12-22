package com.nabracoach.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Calm, eye-friendly light palette ("Paper & Deep Teal")
val BgDark = Color(0xFFF6F8FA)
val SurfaceDark = Color(0xFFFFFFFF)
val SurfaceVariantDark = Color(0xFFF1F5F9)
val CardBorder = Color(0xFFE2E8F0)

val PrimaryTeal = Color(0xFF0F766E)
val PrimaryTealSoft = Color(0xFFE6F4F1)
val AccentIndigo = Color(0xFF2563EB)
val AccentIndigoSoft = Color(0xFFEFF6FF)
val AccentAmber = Color(0xFFB45309)
val AccentAmberSoft = Color(0xFFFFFBEB)
val AccentRose = Color(0xFFDC2626)
val AccentEmerald = Color(0xFF15803D)
val AccentEmeraldSoft = Color(0xFFECFDF5)

val TextPrimary = Color(0xFF0F172A)
val TextSecondary = Color(0xFF475569)
val TextMuted = Color(0xFF64748B)

private val NabraColorScheme = lightColorScheme(
    primary = PrimaryTeal,
    onPrimary = Color.White,
    primaryContainer = PrimaryTealSoft,
    onPrimaryContainer = PrimaryTeal,
    secondary = AccentIndigo,
    onSecondary = Color.White,
    secondaryContainer = AccentIndigoSoft,
    onSecondaryContainer = AccentIndigo,
    tertiary = AccentAmber,
    onTertiary = Color.White,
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
