package com.livingroom.tvlauncher.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.livingroom.tvlauncher.data.NowPlayingState
import com.livingroom.tvlauncher.ui.theme.TvPalette
import java.util.Locale

@Composable
fun SpotifyNowPlayingCard(
    nowPlaying: NowPlayingState?,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = nowPlaying != null,
        enter = fadeIn() + slideInVertically { it / 4 },
        exit = fadeOut() + slideOutVertically { it / 4 },
        modifier = modifier
    ) {
        if (nowPlaying != null) {
            Row(
                modifier = Modifier
                    .width(252.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(Brush.linearGradient(listOf(nowPlaying.ambientStart, nowPlaying.ambientEnd)))
                    .border(1.dp, nowPlaying.accentBorder, RoundedCornerShape(13.dp))
                    .padding(horizontal = 10.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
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
                    modifier = Modifier
                        .weight(1f)
                        .height(49.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 6.dp)) {
                            Text(
                                text = nowPlaying.title,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = (-0.2).sp,
                                color = TvPalette.TextPrimary
                            )
                            if (nowPlaying.subtitle.isNotEmpty()) {
                                Text(
                                    text = nowPlaying.subtitle,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(top = 2.dp),
                                    fontSize = 7.75.sp,
                                    color = TvPalette.TextSecondary
                                )
                            }
                        }

                        SpotifyBadge(modifier = Modifier.size(12.dp))
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        val frac = (nowPlaying.positionMs.toFloat() / maxOf(1L, nowPlaying.durationMs).toFloat())
                            .coerceIn(0f, 1f)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(2.dp)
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
                                style = TextStyle(
                                    fontSize = 6.25.sp,
                                    fontWeight = FontWeight.Medium,
                                    fontFeatureSettings = "tnum",
                                    color = TvPalette.TextMuted
                                )
                            )
                        }
                    }
                }
            }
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
