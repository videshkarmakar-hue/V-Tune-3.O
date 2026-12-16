package com.music.bitchord.ui.player

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cast
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.FastRewind
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.VolumeDown
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.music.bitchord.ui.components.optimizedHazeEffect
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeSource
import kotlin.math.roundToLong

/**
 * The "Midnight Glass Sheet" Now Playing skin, ported from the standalone
 * `midnight-glass-player-mockup.html` spec in the repo root.
 *
 * This composable is deliberately self contained: it owns no playback state.
 * A host (the phone player or a preview) supplies [MidnightGlassPlayerState]
 * and reacts to the callbacks, so the same skin can be driven by Media3 later
 * without this file changing.
 */
data class MidnightGlassPlayerState(
    val title: String = "What Jhumka?",
    val artist: String = "Arijit Singh",
    val playlist: String = "Bollywood Recharger",
    val artworkUrl: String? = null,
    val isPlaying: Boolean = false,
    val positionSeconds: Long = 0L,
    val durationSeconds: Long = 213L,
    /** 0f..1f, as in the mockup's 0..100 volume input. */
    val volume: Float = 0.24f,
    /** Plain lines for the sheet's lyrics pane; empty shows an unavailable note. */
    val lyrics: List<String> = emptyList(),
    /** Index of the line the playhead is currently on. */
    val activeLyricIndex: Int = -1,
    /** Titles for the sheet's up-next pane. */
    val queue: List<String> = emptyList(),
    val activeQueueIndex: Int = -1,
)

private enum class MidnightPane { None, Lyrics, Queue }

private object MidnightGlass {
    val Primary = Color(0xFF232526)
    val Secondary = Color(0xFF414345)
    val White = Color(0xFFFFFFFF)
    val Subdued = Color(0xFFEBE3EF)

    val GlassBorder = Color.White.copy(alpha = 0.25f)
    val Hairline = Color.White.copy(alpha = 0.15f)
    val Track = Color.White.copy(alpha = 0.20f)
    val Grabber = Color.White.copy(alpha = 0.30f)

    val PageMargin = 24.dp
    val SectionGap = 24.dp
    val SheetRadius = 28.dp

    val GlassShape = RoundedCornerShape(percent = 50)
}

private fun formatTime(seconds: Long): String {
    val minutes = seconds / 60
    val secs = seconds % 60
    return "$minutes:${if (secs < 10) "0" else ""}$secs"
}

/**
 * The frosted slab behind every glass surface on this screen. The mockup asks
 * for `backdrop-blur-2xl` over a midnight fill with a hairline white border;
 * Haze samples the hero artwork and the gradient behind the sheet.
 */
@Composable
private fun Modifier.midnightGlass(haze: HazeState, fill: Color): Modifier {
    val style = HazeStyle(
        backgroundColor = fill,
        tints = listOf(HazeTint(Color.White.copy(alpha = 0.06f))),
        blurRadius = 24.dp,
        noiseFactor = 0f,
        fallbackTint = HazeTint(fill.copy(alpha = 0.85f)),
    )
    return optimizedHazeEffect(state = haze, style = style)
}

@Composable
private fun GlassIconButton(
    icon: ImageVector,
    contentDescription: String,
    haze: HazeState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: androidx.compose.ui.unit.Dp = 40.dp,
    iconSize: androidx.compose.ui.unit.Dp = 20.dp,
    tint: Color = MidnightGlass.White,
) {
    Box(
        modifier = modifier
            .size(size)
            .shadow(8.dp, CircleShape)
            .clip(CircleShape)
            .midnightGlass(haze, MidnightGlass.Primary.copy(alpha = 0.65f))
            .border(1.dp, MidnightGlass.GlassBorder, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = contentDescription, modifier = Modifier.size(iconSize), tint = tint)
    }
}

@Composable
private fun GlassChip(
    label: String,
    haze: HazeState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .heightIn(min = 32.dp)
            .clip(MidnightGlass.GlassShape)
            .midnightGlass(haze, Color.White.copy(alpha = 0.10f))
            .border(1.dp, MidnightGlass.GlassBorder, MidnightGlass.GlassShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Rounded.MusicNote,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = MidnightGlass.White,
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = label,
                color = MidnightGlass.White,
                fontSize = 12.sp,
                fontWeight = androidx.compose.ui.text.font.FontWeight.W500,
                letterSpacing = 0.4.sp,
            )
        }
    }
}

@Composable
fun MidnightGlassPlayerScreen(
    state: MidnightGlassPlayerState,
    onMinimize: () -> Unit,
    onMore: () -> Unit,
    onLyrics: () -> Unit,
    onSeek: (Long) -> Unit,
    onTogglePlay: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onVolumeChange: (Float) -> Unit,
    onSyncedLyrics: () -> Unit,
    onCast: () -> Unit,
    onQueue: () -> Unit,
    onDevice: () -> Unit,
    onJumpTo: (Int) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val haze = remember { HazeState() }
    var pane by remember { mutableStateOf(MidnightPane.None) }
    val duration = state.durationSeconds.coerceAtLeast(1L)
    val position = state.positionSeconds.coerceIn(0L, duration)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    listOf(MidnightGlass.Primary, MidnightGlass.Secondary, MidnightGlass.Primary),
                ),
            ),
    ) {
        // Full-bleed hero artwork, 500px in the spec, with the top-to-midnight fade.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(500.dp)
                .hazeSource(haze),
        ) {
            if (state.artworkUrl != null) {
                AsyncImage(
                    model = state.artworkUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Box(Modifier.fillMaxSize().background(MidnightGlass.Secondary))
            }
            Box(
                Modifier.fillMaxSize().background(
                    Brush.verticalGradient(
                        listOf(
                            MidnightGlass.Primary.copy(alpha = 0.5f),
                            Color.Transparent,
                            MidnightGlass.Primary,
                        ),
                    ),
                ),
            )
        }

        Column(Modifier.fillMaxSize()) {
            // Floating midnight glass header.
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = MidnightGlass.PageMargin)
                    .padding(top = 24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                GlassIconButton(
                    icon = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = "Minimize player",
                    haze = haze,
                    onClick = onMinimize,
                )

                Box(
                    modifier = Modifier
                        .heightIn(min = 32.dp)
                        .clip(MidnightGlass.GlassShape)
                        .midnightGlass(haze, MidnightGlass.Primary.copy(alpha = 0.65f))
                        .border(1.dp, MidnightGlass.GlassBorder, MidnightGlass.GlassShape)
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = state.playlist,
                        color = MidnightGlass.White,
                        fontSize = 12.sp,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.W500,
                        letterSpacing = 0.4.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                GlassIconButton(
                    icon = Icons.Rounded.MoreHoriz,
                    contentDescription = "More track options",
                    haze = haze,
                    onClick = onMore,
                )
            }

            // The artwork stays visible above the sheet, as in the mockup.
            Spacer(Modifier.weight(1f))

            // Frosted bottom sheet.
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = MidnightGlass.SheetRadius, topEnd = MidnightGlass.SheetRadius))
                    .midnightGlass(haze, MidnightGlass.Primary.copy(alpha = 0.70f))
                    .background(MidnightGlass.Primary.copy(alpha = 0.55f))
                    .padding(horizontal = MidnightGlass.PageMargin)
                    .padding(top = 16.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(MidnightGlass.SectionGap),
            ) {
                // Sheet grabber + hairline top border.
                Box(
                    Modifier
                        .size(width = 32.dp, height = 4.dp)
                        .clip(MidnightGlass.GlassShape)
                        .background(MidnightGlass.Grabber)
                        .align(Alignment.CenterHorizontally),
                )

                // Track title, artist and lyrics chip.
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top,
                ) {
                    Column(Modifier.weight(1f, fill = false)) {
                        Text(
                            text = state.title,
                            color = MidnightGlass.White,
                            fontSize = 22.sp,
                            fontWeight = androidx.compose.ui.text.font.FontWeight.W600,
                            letterSpacing = (-0.2).sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = state.artist,
                            color = MidnightGlass.Subdued,
                            fontSize = 14.sp,
                            fontWeight = androidx.compose.ui.text.font.FontWeight.W400,
                            letterSpacing = 0.25.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(Modifier.width(16.dp))
                    GlassChip(
                        label = "Lyrics",
                        haze = haze,
                        onClick = { onLyrics(); pane = MidnightPane.Lyrics },
                    )
                }

                // Scrubber.
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Slider(
                        value = position.toFloat(),
                        onValueChange = { onSeek(it.roundToLong().coerceIn(0L, duration)) },
                        valueRange = 0f..duration.toFloat(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(20.dp),
                        colors = SliderDefaults.colors(
                            thumbColor = MidnightGlass.White,
                            activeTrackColor = MidnightGlass.White,
                            inactiveTrackColor = MidnightGlass.Track,
                            activeTickColor = Color.Transparent,
                            inactiveTickColor = Color.Transparent,
                        ),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = formatTime(position),
                            color = MidnightGlass.Subdued,
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace,
                        )
                        Text(
                            text = "-${formatTime(duration - position)}",
                            color = MidnightGlass.Subdued,
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace,
                        )
                    }
                }

                // Floating glass transport pill.
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(
                        modifier = Modifier
                            .clip(MidnightGlass.GlassShape)
                            .midnightGlass(haze, Color.White.copy(alpha = 0.10f))
                            .border(1.dp, MidnightGlass.GlassBorder, MidnightGlass.GlassShape)
                            .padding(horizontal = 24.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(24.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onPrevious),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                Icons.Rounded.FastRewind,
                                contentDescription = "Previous track",
                                modifier = Modifier.size(28.dp),
                                tint = MidnightGlass.White,
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .shadow(12.dp, CircleShape)
                                .clip(CircleShape)
                                .background(MidnightGlass.White)
                                .clickable(onClick = onTogglePlay),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (state.isPlaying) "Pause" else "Play",
                                modifier = Modifier.size(34.dp),
                                tint = MidnightGlass.Primary,
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onNext),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                Icons.Rounded.FastForward,
                                contentDescription = "Next track",
                                modifier = Modifier.size(28.dp),
                                tint = MidnightGlass.White,
                            )
                        }
                    }
                }

                // Volume.
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Rounded.VolumeDown,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = MidnightGlass.Subdued,
                    )
                    Spacer(Modifier.width(8.dp))
                    Slider(
                        value = (state.volume * 100f).coerceIn(0f, 100f),
                        onValueChange = { onVolumeChange((it / 100f).coerceIn(0f, 1f)) },
                        valueRange = 0f..100f,
                        modifier = Modifier
                            .weight(1f)
                            .height(20.dp),
                        colors = SliderDefaults.colors(
                            thumbColor = MidnightGlass.White,
                            activeTrackColor = MidnightGlass.White,
                            inactiveTrackColor = MidnightGlass.Track,
                            activeTickColor = Color.Transparent,
                            inactiveTickColor = Color.Transparent,
                        ),
                    )
                    Spacer(Modifier.width(8.dp))
                    Icon(
                        Icons.Rounded.VolumeUp,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = MidnightGlass.Subdued,
                    )
                }

                // Utility dock and device pill.
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(Modifier.fillMaxWidth().height(1.dp).background(MidnightGlass.Hairline))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row {
                            PlainIconButton(
                                Icons.Rounded.FormatQuote,
                                "Synced lyrics",
                                { onSyncedLyrics(); pane = MidnightPane.Lyrics },
                            )
                            PlainIconButton(Icons.Rounded.Cast, "Cast to device", onCast)
                            PlainIconButton(
                                Icons.Rounded.QueueMusic,
                                "Up next queue",
                                { onQueue(); pane = MidnightPane.Queue },
                            )
                        }
                        Box(
                            modifier = Modifier
                                .heightIn(min = 28.dp)
                                .clip(MidnightGlass.GlassShape)
                                .background(Color.White.copy(alpha = 0.10f))
                                .border(1.dp, MidnightGlass.GlassBorder, MidnightGlass.GlassShape)
                                .clickable(onClick = onDevice)
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Rounded.Smartphone,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp),
                                    tint = MidnightGlass.White,
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "This phone",
                                    color = MidnightGlass.White,
                                    fontSize = 11.sp,
                                    fontWeight = androidx.compose.ui.text.font.FontWeight.W500,
                                    letterSpacing = 0.4.sp,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Lyrics and up-next are kept inside the skin so the mockup's two
        // secondary buttons do something real without leaving this theme.
        if (pane != MidnightPane.None) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.45f))
                    .clickable { pane = MidnightPane.None },
                contentAlignment = Alignment.BottomCenter,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 460.dp)
                        .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                        .midnightGlass(haze, MidnightGlass.Primary.copy(alpha = 0.92f))
                        .background(MidnightGlass.Primary.copy(alpha = 0.88f))
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = if (pane == MidnightPane.Lyrics) "Lyrics" else "Up next",
                            color = MidnightGlass.White,
                            fontSize = 16.sp,
                            fontWeight = androidx.compose.ui.text.font.FontWeight.W600,
                        )
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .clickable { pane = MidnightPane.None },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                Icons.Rounded.Close,
                                contentDescription = "Close",
                                modifier = Modifier.size(18.dp),
                                tint = MidnightGlass.White,
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    LazyColumn {
                        if (pane == MidnightPane.Lyrics) {
                            if (state.lyrics.isEmpty()) {
                                item {
                                    Text(
                                        text = "Lyrics aren't available for this track.",
                                        color = MidnightGlass.Subdued,
                                        fontSize = 14.sp,
                                    )
                                }
                            } else {
                                items(state.lyrics.size) { index ->
                                    val active = index == state.activeLyricIndex
                                    Text(
                                        text = state.lyrics[index],
                                        color = if (active) MidnightGlass.White else MidnightGlass.Subdued.copy(alpha = 0.65f),
                                        fontSize = if (active) 18.sp else 15.sp,
                                        fontWeight = if (active) {
                                            androidx.compose.ui.text.font.FontWeight.W600
                                        } else {
                                            androidx.compose.ui.text.font.FontWeight.W400
                                        },
                                        modifier = Modifier.padding(vertical = 6.dp),
                                    )
                                }
                            }
                        } else {
                            if (state.queue.isEmpty()) {
                                item {
                                    Text(
                                        text = "Nothing up next.",
                                        color = MidnightGlass.Subdued,
                                        fontSize = 14.sp,
                                    )
                                }
                            } else {
                                items(state.queue.size) { index ->
                                    Text(
                                        text = state.queue[index],
                                        color = if (index == state.activeQueueIndex) {
                                            MidnightGlass.White
                                        } else {
                                            MidnightGlass.Subdued
                                        },
                                        fontSize = 14.sp,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                onJumpTo(index)
                                                pane = MidnightPane.None
                                            }
                                            .padding(vertical = 10.dp),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlainIconButton(icon: ImageVector, label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = label, modifier = Modifier.size(20.dp), tint = MidnightGlass.Subdued)
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 884)
@Composable
private fun MidnightGlassPlayerPreview() {
    MaterialTheme {
        MidnightGlassPlayerScreen(
            state = MidnightGlassPlayerState(),
            onMinimize = {},
            onMore = {},
            onLyrics = {},
            onSeek = {},
            onTogglePlay = {},
            onPrevious = {},
            onNext = {},
            onVolumeChange = {},
            onSyncedLyrics = {},
            onCast = {},
            onQueue = {},
            onDevice = {},
        )
    }
}
