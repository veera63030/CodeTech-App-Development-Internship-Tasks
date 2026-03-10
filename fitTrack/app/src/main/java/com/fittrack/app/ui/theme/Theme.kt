package com.fittrack.app.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// ── Colours ───────────────────────────────────────────────────────────────────
val Indigo500   = Color(0xFF6366F1)
val Indigo300   = Color(0xFFA5B4FC)
val Indigo800   = Color(0xFF3730A3)
val Cyan400     = Color(0xFF22D3EE)
val Orange400   = Color(0xFFFB923C)
val Red400      = Color(0xFFF87171)
val Green400    = Color(0xFF4ADE80)
val Surface800  = Color(0xFF1E1E2E)
val Surface900  = Color(0xFF0F0F1A)
val OnSurface   = Color(0xFFE2E8F0)
val SurfaceVar  = Color(0xFF2D2D44)

private val DarkColorScheme = darkColorScheme(
    primary           = Indigo500,
    onPrimary         = Color.White,
    primaryContainer  = Color(0xFF312E81),
    onPrimaryContainer = Indigo300,
    secondary         = Cyan400,
    onSecondary       = Color.Black,
    tertiary          = Orange400,
    background        = Surface900,
    surface           = Surface800,
    surfaceVariant    = SurfaceVar,
    onSurface         = OnSurface,
    onSurfaceVariant  = Color(0xFF94A3B8),
    error             = Red400,
    onError           = Color.Black,
    errorContainer    = Color(0xFF7F1D1D),
    onErrorContainer  = Red400,
    outline           = Color(0xFF374151)
)

// Light scheme (optional – app defaults to dark)
private val LightColorScheme = lightColorScheme(
    primary           = Indigo800,
    onPrimary         = Color.White,
    primaryContainer  = Indigo300,
    onPrimaryContainer = Indigo800,
    secondary         = Color(0xFF0891B2),
    onSecondary       = Color.White,
    tertiary          = Color(0xFFEA580C),
    background        = Color(0xFFF8FAFC),
    surface           = Color.White,
    surfaceVariant    = Color(0xFFE2E8F0),
    onSurface         = Color(0xFF0F172A),
    onSurfaceVariant  = Color(0xFF475569),
    error             = Color(0xFFDC2626),
    outline           = Color(0xFFCBD5E1)
)

@Composable
fun FitTrackTheme(
    darkTheme: Boolean = true,  // Default dark
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography  = Typography(),
        content     = content
    )
}
