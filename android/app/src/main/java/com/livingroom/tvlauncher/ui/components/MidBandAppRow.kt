package com.livingroom.tvlauncher.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.livingroom.tvlauncher.data.CoreAppId
import com.livingroom.tvlauncher.data.CoreAppSpec
import com.livingroom.tvlauncher.ui.theme.TvPalette

@Composable
fun MidBandAppRow(
    apps: List<CoreAppSpec>,
    focusRequesters: List<FocusRequester>,
    onAppClick: (CoreAppSpec) -> Unit,
    onMoveUpFromTile: (Int) -> Unit,
    onMoveDownFromTile: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val playFocusSound = rememberFocusClickSound()
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        apps.forEachIndexed { index, spec ->
            FullAppTile(
                spec = spec,
                focusRequester = focusRequesters[index],
                playFocusSound = playFocusSound,
                onClick = { onAppClick(spec) },
                onMoveUpToWidget = { onMoveUpFromTile(index) },
                onMoveDownToShelf = { onMoveDownFromTile(index) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun FullAppTile(
    spec: CoreAppSpec,
    focusRequester: FocusRequester,
    playFocusSound: () -> Unit,
    onClick: () -> Unit,
    onMoveUpToWidget: () -> Unit,
    onMoveDownToShelf: () -> Unit,
    modifier: Modifier = Modifier
) {
    var focused by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = if (focused) 1.07f else 1.0f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "tileScale"
    )
    val liftY by animateFloatAsState(
        targetValue = if (focused) -5f else 0f,
        animationSpec = tween(durationMillis = 200),
        label = "tileLift"
    )
    val bgColor by animateColorAsState(
        targetValue = if (focused) TvPalette.TileFocusedBg else Color(0x7012161E),
        animationSpec = tween(durationMillis = 200),
        label = "tileBg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (focused) Color.White else TvPalette.GlassBorder,
        animationSpec = tween(durationMillis = 200),
        label = "tileBorder"
    )
    val tileShape = RoundedCornerShape(12.dp)

    Box(
        modifier = modifier
            .height(53.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                translationY = liftY
            }
            .tvFocusGlow(focused = focused, shape = tileShape, elevation = 14.dp)
            .clip(tileShape)
            .background(bgColor)
            .border(BorderStroke(1.dp, borderColor), tileShape)
            .focusRequester(focusRequester)
            .onFocusChanged {
                if (it.isFocused && !focused) playFocusSound()
                focused = it.isFocused
            }
            .onPreviewKeyEvent { event ->
                if (event.type == KeyEventType.KeyDown) {
                    when (event.key) {
                        Key.DirectionUp -> {
                            onMoveUpToWidget()
                            true
                        }
                        Key.DirectionDown -> {
                            onMoveDownToShelf()
                            true
                        }
                        else -> false
                    }
                } else {
                    false
                }
            }
            .focusable()
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        AppBrandMark(id = spec.id, focused = focused)
    }
}

@Composable
private fun AppBrandMark(id: CoreAppId, focused: Boolean) {
    val restMono = Color(0xDBFFFFFF)
    val inkColor = if (focused) Color(0xFF0F172A) else restMono
    val cutoutColor = if (focused) Color.White else Color(0xD112161E)

    when (id) {
        CoreAppId.NETFLIX -> {
            Text(
                text = "NETFLIX",
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 12.5.sp,
                letterSpacing = 0.9.sp,
                color = if (focused) Color(0xFFE50914) else restMono
            )
        }

        CoreAppId.YOUTUBE -> {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Canvas(modifier = Modifier.size(width = 18.dp, height = 13.dp)) {
                    drawRoundRect(
                        color = if (focused) Color(0xFFFF0000) else restMono,
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                    )
                    val tri = Path().apply {
                        moveTo(size.width * 0.40f, size.height * 0.27f)
                        lineTo(size.width * 0.40f, size.height * 0.73f)
                        lineTo(size.width * 0.69f, size.height * 0.50f)
                        close()
                    }
                    drawPath(tri, color = cutoutColor)
                }
                Text(
                    text = "YouTube",
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.5.sp,
                    letterSpacing = (-0.3).sp,
                    color = inkColor
                )
            }
        }

        CoreAppId.STREMIO -> {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Canvas(modifier = Modifier.size(15.dp)) {
                    val diamond = Path().apply {
                        moveTo(size.width * 0.50f, 0f)
                        lineTo(size.width, size.height * 0.50f)
                        lineTo(size.width * 0.50f, size.height)
                        lineTo(0f, size.height * 0.50f)
                        close()
                    }
                    drawPath(diamond, color = if (focused) Color(0xFF7B5BF5) else restMono)
                    val play = Path().apply {
                        moveTo(size.width * 0.40f, size.height * 0.30f)
                        lineTo(size.width * 0.40f, size.height * 0.70f)
                        lineTo(size.width * 0.72f, size.height * 0.50f)
                        close()
                    }
                    drawPath(play, color = cutoutColor)
                }
                Text(
                    text = "stremio",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 10.25.sp,
                    letterSpacing = (-0.1).sp,
                    color = inkColor
                )
            }
        }

        CoreAppId.PRIME_VIDEO -> {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = "prime video",
                    modifier = Modifier.padding(bottom = 6.dp),
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.25.sp,
                    letterSpacing = (-0.1).sp,
                    color = inkColor
                )
                Canvas(modifier = Modifier.size(width = 36.dp, height = 16.dp).padding(top = 10.dp)) {
                    val strokeColor = if (focused) Color(0xFF00A8E1) else restMono
                    val smile = Path().apply {
                        moveTo(size.width * 0.16f, size.height * 0.25f)
                        quadraticTo(size.width * 0.52f, size.height * 0.95f, size.width * 0.85f, size.height * 0.25f)
                    }
                    drawPath(
                        smile,
                        color = strokeColor,
                        style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round)
                    )
                    val tip = Path().apply {
                        moveTo(size.width * 0.77f, size.height * 0.16f)
                        lineTo(size.width * 0.88f, size.height * 0.25f)
                        lineTo(size.width * 0.81f, size.height * 0.58f)
                    }
                    drawPath(
                        tip,
                        color = strokeColor,
                        style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }
            }
        }

        CoreAppId.SPOTIFY -> {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Canvas(modifier = Modifier.size(13.dp)) {
                    val w = size.width
                    val h = size.height
                    drawCircle(color = if (focused) Color(0xFF1DB954) else restMono)
                    listOf(0.40f, 0.54f, 0.67f).forEachIndexed { idx, y ->
                        val p = Path().apply {
                            moveTo(w * (0.28f + idx * 0.04f), h * y)
                            quadraticTo(w * 0.50f, h * (y - 0.06f), w * (0.74f - idx * 0.04f), h * (y + 0.03f))
                        }
                        drawPath(
                            p,
                            color = Color(0xFF0B0F17),
                            style = Stroke(width = 1.1.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                }
                Text(
                    text = "Spotify",
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.25.sp,
                    letterSpacing = (-0.2).sp,
                    color = inkColor
                )
            }
        }

        CoreAppId.LES_MILLS -> {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "LES MILLS",
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.sp,
                    letterSpacing = 1.1.sp,
                    color = inkColor
                )
                Canvas(modifier = Modifier.size(8.dp)) {
                    val plusColor = if (focused) Color(0xFFF97316) else restMono
                    val t = size.width * 0.24f
                    drawRect(
                        color = plusColor,
                        topLeft = Offset((size.width - t) / 2f, 0f),
                        size = Size(t, size.height)
                    )
                    drawRect(
                        color = plusColor,
                        topLeft = Offset(0f, (size.height - t) / 2f),
                        size = Size(size.width, t)
                    )
                }
            }
        }
    }
}
