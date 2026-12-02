package com.livingroom.tvlauncher.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.livingroom.tvlauncher.data.NowPlayingState
import com.livingroom.tvlauncher.ui.theme.TvPalette
import java.util.Locale
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun SpotifyNowPlayingCard(
    nowPlaying: NowPlayingState?,
    headerFocusRequester: FocusRequester,
    prevFocusRequester: FocusRequester,
    playPauseFocusRequester: FocusRequester,
    nextFocusRequester: FocusRequester,
    onOpenApp: () -> Unit,
    onPrevious: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit,
    onMoveUpToDrawer: () -> Unit,
    onMoveRight: () -> Unit,
    onMoveDown: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = nowPlaying != null,
        enter = fadeIn() + slideInVertically { it / 4 },
        exit = fadeOut() + slideOutVertically { it / 4 },
        modifier = modifier
    ) {
        if (nowPlaying != null) {
            val playFocusSound = rememberFocusClickSound()
            var headerFocused by remember { mutableStateOf(false) }
            var prevFocused by remember { mutableStateOf(false) }
            var playPauseFocused by remember { mutableStateOf(false) }
            var nextFocused by remember { mutableStateOf(false) }
            val cardFocused = headerFocused || prevFocused || playPauseFocused || nextFocused
            val headerShape = RoundedCornerShape(10.dp)

            Column(
                modifier = Modifier
                    .width(268.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Brush.linearGradient(listOf(nowPlaying.ambientStart, nowPlaying.ambientEnd)))
                    .border(
                        1.dp,
                        if (cardFocused) Color(0xCCFFFFFF) else nowPlaying.accentBorder,
                        RoundedCornerShape(16.dp)
                    )
                    .padding(horizontal = 11.dp, vertical = 9.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                // Top Interactive Header (Open Spotify)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .tvFocusGlow(focused = headerFocused, shape = headerShape, glowColor = Color(0x4A1DB954), elevation = 10.dp)
                        .clip(headerShape)
                        .background(if (headerFocused) Color(0x2BFFFFFF) else Color.Transparent)
                        .border(
                            BorderStroke(
                                1.dp,
                                if (headerFocused) Color(0xE6FFFFFF) else Color.Transparent
                            ),
                            headerShape
                        )
                        .focusRequester(headerFocusRequester)
                        .onFocusChanged {
                            if (it.isFocused && !headerFocused) playFocusSound()
                            headerFocused = it.isFocused
                        }
                        .onPreviewKeyEvent { event ->
                            if (event.type == KeyEventType.KeyDown) {
                                when (event.key) {
                                    Key.DirectionUp -> {
                                        onMoveUpToDrawer()
                                        true
                                    }
                                    Key.DirectionDown -> {
                                        runCatching { playPauseFocusRequester.requestFocus() }
                                        true
                                    }
                                    Key.DirectionRight -> {
                                        onMoveRight()
                                        true
                                    }
                                    else -> false
                                }
                            } else {
                                false
                            }
                        }
                        .focusable()
                        .clickable(onClick = onOpenApp)
                        .padding(horizontal = 5.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Brush.linearGradient(listOf(Color(0xFF1B4332), Color(0xFF0F172A), Color(0xFFB45309))))
                            .border(1.dp, Color(0x29FFFFFF), RoundedCornerShape(8.dp))
                    ) {
                        if (nowPlaying.artwork != null) {
                            Image(
                                bitmap = nowPlaying.artwork.asImageBitmap(),
                                contentDescription = nowPlaying.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(1.5.dp)
                    ) {
                        Text(
                            text = nowPlaying.title,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            fontSize = 10.75.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = (-0.2).sp,
                            color = TvPalette.TextPrimary
                        )
                        val subLine = when {
                            headerFocused -> "Open Spotify ›"
                            nowPlaying.subtitle.isNotEmpty() -> nowPlaying.subtitle
                            else -> if (nowPlaying.isPlaying) "Spotify · Playing" else "Spotify · Paused"
                        }
                        Text(
                            text = subLine,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            fontSize = 7.5.sp,
                            fontWeight = if (headerFocused) FontWeight.Medium else FontWeight.Normal,
                            color = if (headerFocused) Color(0xF5FFFFFF) else TvPalette.TextSecondary
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            LiveWaveform(
                                playing = nowPlaying.isPlaying,
                                modifier = Modifier.size(width = 14.dp, height = 10.dp)
                            )
                            SpotifyBadge(modifier = Modifier.size(11.dp))
                        }
                    }
                }

                // Middle Live Progress Bar + Timestamps
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    val frac = (nowPlaying.positionMs.toFloat() / maxOf(1L, nowPlaying.durationMs).toFloat())
                        .coerceIn(0f, 1f)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.5.dp)
                            .clip(CircleShape)
                            .background(Color(0x2EFFFFFF))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(frac)
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .background(Color(0xF0FFFFFF))
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = formatMs(nowPlaying.positionMs),
                            maxLines = 1,
                            softWrap = false,
                            style = TextStyle(
                                fontSize = 6.25.sp,
                                fontWeight = FontWeight.Medium,
                                fontFeatureSettings = "tnum",
                                color = TvPalette.TextMuted
                            )
                        )
                        val rem = maxOf(0L, nowPlaying.durationMs - nowPlaying.positionMs)
                        Text(
                            text = "-" + formatMs(rem),
                            maxLines = 1,
                            softWrap = false,
                            style = TextStyle(
                                fontSize = 6.25.sp,
                                fontWeight = FontWeight.Medium,
                                fontFeatureSettings = "tnum",
                                color = TvPalette.TextMuted
                            )
                        )
                    }
                }

                // Bottom Circular Transport Controls (Expand-on-Focus: Previous / Play-Pause / Next)
                AnimatedVisibility(
                    visible = cardFocused,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 1.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TransportButton(
                            kind = TransportKind.PREVIOUS,
                            buttonSize = 26.dp,
                            focusRequester = prevFocusRequester,
                            onFocusChange = { prevFocused = it },
                            onClick = onPrevious,
                            onKeyNav = { key ->
                                when (key) {
                                    Key.DirectionUp -> {
                                        runCatching { headerFocusRequester.requestFocus() }
                                        true
                                    }
                                    Key.DirectionRight -> {
                                        runCatching { playPauseFocusRequester.requestFocus() }
                                        true
                                    }
                                    Key.DirectionDown -> {
                                        onMoveDown(0)
                                        true
                                    }
                                    else -> false
                                }
                            }
                        )

                        TransportButton(
                            kind = if (nowPlaying.isPlaying) TransportKind.PAUSE else TransportKind.PLAY,
                            buttonSize = 30.dp,
                            focusRequester = playPauseFocusRequester,
                            onFocusChange = { playPauseFocused = it },
                            onClick = onTogglePlayPause,
                            onKeyNav = { key ->
                                when (key) {
                                    Key.DirectionUp -> {
                                        runCatching { headerFocusRequester.requestFocus() }
                                        true
                                    }
                                    Key.DirectionLeft -> {
                                        runCatching { prevFocusRequester.requestFocus() }
                                        true
                                    }
                                    Key.DirectionRight -> {
                                        runCatching { nextFocusRequester.requestFocus() }
                                        true
                                    }
                                    Key.DirectionDown -> {
                                        onMoveDown(1)
                                        true
                                    }
                                    else -> false
                                }
                            }
                        )

                        TransportButton(
                            kind = TransportKind.NEXT,
                            buttonSize = 26.dp,
                            focusRequester = nextFocusRequester,
                            onFocusChange = { nextFocused = it },
                            onClick = onNext,
                            onKeyNav = { key ->
                                when (key) {
                                    Key.DirectionUp -> {
                                        runCatching { headerFocusRequester.requestFocus() }
                                        true
                                    }
                                    Key.DirectionLeft -> {
                                        runCatching { playPauseFocusRequester.requestFocus() }
                                        true
                                    }
                                    Key.DirectionRight -> {
                                        onMoveRight()
                                        true
                                    }
                                    Key.DirectionDown -> {
                                        onMoveDown(2)
                                        true
                                    }
                                    else -> false
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

private enum class TransportKind {
    PREVIOUS,
    PLAY,
    PAUSE,
    NEXT
}

@Composable
private fun TransportButton(
    kind: TransportKind,
    buttonSize: Dp,
    focusRequester: FocusRequester,
    onFocusChange: (Boolean) -> Unit,
    onClick: () -> Unit,
    onKeyNav: (Key) -> Boolean
) {
    val playFocusSound = rememberFocusClickSound()
    var focused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (focused) 1.12f else 1.0f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "transportScale"
    )
    val tint = if (focused) Color(0xFF0F172A) else Color(0xF5FFFFFF)

    Box(
        modifier = Modifier
            .size(buttonSize)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .tvFocusGlow(focused = focused, shape = CircleShape, elevation = 10.dp)
            .clip(CircleShape)
            .background(if (focused) Color(0xF5FFFFFF) else Color(0x26FFFFFF))
            .border(
                BorderStroke(1.dp, if (focused) Color.White else Color(0x38FFFFFF)),
                CircleShape
            )
            .focusRequester(focusRequester)
            .onFocusChanged {
                if (it.isFocused && !focused) playFocusSound()
                focused = it.isFocused
                onFocusChange(it.isFocused)
            }
            .onPreviewKeyEvent { event ->
                if (event.type == KeyEventType.KeyDown) onKeyNav(event.key) else false
            }
            .focusable()
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(buttonSize * 0.44f)) {
            val w = size.width
            val h = size.height
            when (kind) {
                TransportKind.PREVIOUS -> {
                    val barW = w * 0.14f
                    drawRect(color = tint, topLeft = Offset(w * 0.08f, h * 0.14f), size = Size(barW, h * 0.72f))
                    val tri = Path().apply {
                        moveTo(w * 0.30f, h * 0.50f)
                        lineTo(w * 0.90f, h * 0.14f)
                        lineTo(w * 0.90f, h * 0.86f)
                        close()
                    }
                    drawPath(tri, color = tint)
                }
                TransportKind.NEXT -> {
                    val tri = Path().apply {
                        moveTo(w * 0.10f, h * 0.14f)
                        lineTo(w * 0.70f, h * 0.50f)
                        lineTo(w * 0.10f, h * 0.86f)
                        close()
                    }
                    drawPath(tri, color = tint)
                    val barW = w * 0.14f
                    drawRect(color = tint, topLeft = Offset(w * 0.78f, h * 0.14f), size = Size(barW, h * 0.72f))
                }
                TransportKind.PLAY -> {
                    val tri = Path().apply {
                        moveTo(w * 0.20f, h * 0.12f)
                        lineTo(w * 0.88f, h * 0.50f)
                        lineTo(w * 0.20f, h * 0.88f)
                        close()
                    }
                    drawPath(tri, color = tint)
                }
                TransportKind.PAUSE -> {
                    val barW = w * 0.24f
                    drawRoundRect(
                        color = tint,
                        topLeft = Offset(w * 0.16f, h * 0.14f),
                        size = Size(barW, h * 0.72f),
                        cornerRadius = CornerRadius(barW * 0.4f, barW * 0.4f)
                    )
                    drawRoundRect(
                        color = tint,
                        topLeft = Offset(w * 0.60f, h * 0.14f),
                        size = Size(barW, h * 0.72f),
                        cornerRadius = CornerRadius(barW * 0.4f, barW * 0.4f)
                    )
                }
            }
        }
    }
}

@Composable
private fun LiveWaveform(
    playing: Boolean,
    modifier: Modifier = Modifier
) {
    val phase = if (playing) {
        val transition = rememberInfiniteTransition(label = "waveform")
        transition.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "wavePhase"
        ).value
    } else {
        0f
    }

    Canvas(modifier = modifier) {
        val barWidth = size.width * 0.16f
        val gap = (size.width - barWidth * 4f) / 3f
        val phases = listOf(0f, 1.4f, 2.7f, 0.8f)
        phases.forEachIndexed { idx, offset ->
            val frac = if (playing) {
                0.35f + 0.65f * ((sin(phase + offset) + 1f) * 0.5f)
            } else {
                0.28f
            }
            val barH = size.height * frac
            val x = idx * (barWidth + gap)
            drawRoundRect(
                color = if (playing) Color(0xFF4ADE80) else Color(0x70FFFFFF),
                topLeft = Offset(x, size.height - barH),
                size = Size(barWidth, barH),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
            )
        }
    }
}

@Composable
private fun SpotifyBadge(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        drawCircle(color = Color(0xFF1DB954), radius = w * 0.46f)
        val arcs = listOf(0.40f, 0.53f, 0.65f)
        arcs.forEachIndexed { idx, y ->
            val p = Path().apply {
                moveTo(w * (0.29f + idx * 0.03f), h * y)
                quadraticTo(w * 0.50f, h * (y - 0.06f), w * (0.73f - idx * 0.04f), h * (y + 0.03f))
            }
            drawPath(
                path = p,
                color = Color(0xFF08130C),
                style = Stroke(width = w * 0.075f, cap = StrokeCap.Round)
            )
        }
    }
}

private fun formatMs(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val min = totalSec / 60L
    val sec = totalSec % 60L
    return String.format(Locale.US, "%d:%02d", min, sec)
}
