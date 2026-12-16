package com.music.bitchord.ui.screens

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.music.bitchord.data.settings.PlayerTheme
import com.music.bitchord.ui.player.PlayerSettings

/**
 * True while the screen under it should draw in the Midnight Glass look from
 * `midnight-glass-*-mockup.html`: a midnight gradient behind translucent
 * glass cards instead of the flat sheet surfaces.
 *
 * Provided by [MidnightGlassHost] around one screen at a time, so choosing
 * Midnight once carries the whole player-and-settings chrome while the rest
 * of the app keeps its own material.
 */
val LocalMidnightGlassSettings = compositionLocalOf { false }

/**
 * Glass environment for one screen: while the player theme is Midnight,
 * [content] sees [LocalMidnightGlassSettings] true and a colour scheme whose
 * readable text is white over the gradient; otherwise it passes through
 * untouched.
 *
 * The flag comes from the player theme rather than from the caller so every
 * glass surface (page, top bar, accessory) agrees without a flag to thread
 * through each call site.
 */
@Composable
fun MidnightGlassHost(content: @Composable () -> Unit) {
    val playerTheme by PlayerSettings.playerTheme.collectAsStateWithLifecycle()
    if (playerTheme != PlayerTheme.MIDNIGHT_GLASS) {
        content()
        return
    }
    CompositionLocalProvider(LocalMidnightGlassSettings provides true) {
        MaterialTheme(colorScheme = MidnightGlass.colorScheme(MaterialTheme.colorScheme)) {
            content()
        }
    }
}

/** The shared palette for the midnight glass surfaces. */
object MidnightGlass {
    val Primary = Color(0xFF232526)
    val Secondary = Color(0xFF414345)
    val White = Color(0xFFFFFFFF)
    val Subdued = Color(0xFFEBE3EF)

    val CardFill = Color.White.copy(alpha = 0.10f)
    val CardBorder = Color.White.copy(alpha = 0.20f)
    val Divider = Color.White.copy(alpha = 0.10f)
    val Tint = Color.White.copy(alpha = 0.85f)
    val Subtitle = Color.White.copy(alpha = 0.65f)

    val PageMargin = 20.dp
    val Radius = 20.dp

    /** The diagonal midnight wash the mockups sit on. */
    val Background = Brush.linearGradient(
        listOf(Primary, Secondary, Primary),
    )

    /**
     * [base] with its readable text and outlines turned white for the
     * gradient: every component that takes its colours from the scheme —
     * rows, section titles, dividers, the field's text — follows without
     * naming the glass palette itself.
     */
    fun colorScheme(base: ColorScheme): ColorScheme = base.copy(
        background = Primary,
        onBackground = White,
        surface = Primary,
        onSurface = White,
        surfaceVariant = CardFill,
        onSurfaceVariant = Subtitle,
        outline = CardBorder,
        outlineVariant = Divider,
    )
}
