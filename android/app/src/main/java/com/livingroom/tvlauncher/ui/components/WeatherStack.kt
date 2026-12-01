package com.livingroom.tvlauncher.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.livingroom.tvlauncher.data.PalisadesState
import com.livingroom.tvlauncher.data.SfWeatherState
import com.livingroom.tvlauncher.data.SnowStatusDot
import com.livingroom.tvlauncher.data.WeatherIconType
import com.livingroom.tvlauncher.data.WeatherParser
import com.livingroom.tvlauncher.ui.theme.TvPalette
import kotlin.math.max
import kotlin.math.min

@Composable
fun WeatherStack(
    sf: SfWeatherState,
    palisades: PalisadesState,
    sfFocusRequester: FocusRequester,
    palisadesFocusRequester: FocusRequester,
    onSfClick: () -> Unit,
    onPalisadesClick: () -> Unit,
    onMoveUpFromSf: () -> Unit,
    onMoveLeftFromWeather: () -> Unit,
    onMoveDownFromPalisades: () -> Unit,
    modifier: Modifier = Modifier
) {
    val playFocusSound = rememberFocusClickSound()
    Column(
        modifier = modifier.width(232.dp),
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Apple Weather Inspired SF Card (Celsius, Click / Center opens Detail Modal)
        var sfFocused by remember { mutableStateOf(false) }
        val sfShape = RoundedCornerShape(15.dp)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .tvFocusGlow(focused = sfFocused, shape = sfShape, glowColor = Color(0x4038BDF8), elevation = 12.dp)
                .clip(sfShape)
                .background(if (sfFocused) Color(0x881C2432) else TvPalette.GlassBg)
                .border(
                    BorderStroke(1.dp, if (sfFocused) Color(0xCCFFFFFF) else TvPalette.GlassBorder),
                    sfShape
                )
                .focusRequester(sfFocusRequester)
                .onFocusChanged {
                    if (it.isFocused && !sfFocused) playFocusSound()
                    sfFocused = it.isFocused
                }
                .onPreviewKeyEvent { event ->
                    if (event.type == KeyEventType.KeyDown) {
                        when (event.key) {
                            Key.DirectionUp -> {
                                onMoveUpFromSf()
                                true
                            }
                            Key.DirectionDown -> {
                                runCatching { palisadesFocusRequester.requestFocus() }
                                true
                            }
                            Key.DirectionLeft -> {
                                onMoveLeftFromWeather()
                                true
                            }
                            else -> false
                        }
                    } else {
                        false
                    }
                }
                .focusable()
                .clickable(onClick = onSfClick)
                .padding(horizontal = 13.dp, vertical = 11.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text(
                        text = "San Francisco",
                        fontSize = 7.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = TvPalette.TextSecondary
                    )
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "${sf.tempC}°",
                            style = TextStyle(
                                fontWeight = FontWeight.Light,
                                fontSize = 27.sp,
                                letterSpacing = (-1.1).sp,
                                fontFeatureSettings = "tnum",
                                color = TvPalette.TextPrimary
                            )
                        )
                        Text(
                            text = sf.conditionLabel,
                            modifier = Modifier.padding(bottom = 3.dp),
                            fontSize = 8.5.sp,
                            color = TvPalette.TextSecondary
                        )
                    }
                }

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        WeatherVectorIcon(icon = sf.icon, size = 18.dp)
                        Text(
                            text = "›",
                            fontSize = 9.sp,
                            color = if (sfFocused) Color.White else Color(0x7AFFFFFF)
                        )
                    }
                    Text(
                        text = "H:${sf.highC}°  L:${sf.lowC}°",
                        style = TextStyle(
                            fontSize = 7.5.sp,
                            fontWeight = FontWeight.Medium,
                            fontFeatureSettings = "tnum",
                            color = TvPalette.TextSecondary
                        )
                    )
                }
            }

            Text(
                text = sf.outlook,
                modifier = Modifier.padding(top = 6.dp),
                fontSize = 7.25.sp,
                lineHeight = 10.sp,
                color = Color(0xCCFFFFFF)
            )

            HorizontalDivider(
                modifier = Modifier.padding(top = 8.dp, bottom = 7.dp),
                color = Color(0x1CFFFFFF)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                sf.hourly.forEach { slot ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = slot.label,
                            fontSize = 6.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = TvPalette.TextSecondary,
                            maxLines = 1,
                            softWrap = false
                        )
                        WeatherVectorIcon(icon = slot.icon, size = 11.dp)
                        Text(
                            text = "${slot.tempC}°",
                            maxLines = 1,
                            softWrap = false,
                            style = TextStyle(
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Medium,
                                fontFeatureSettings = "tnum",
                                color = TvPalette.TextPrimary
                            )
                        )
                    }
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(top = 7.dp, bottom = 7.dp),
                color = Color(0x1CFFFFFF)
            )

            val weekMin = sf.weekly.minOfOrNull { it.lowC } ?: 5
            val weekMax = sf.weekly.maxOfOrNull { it.highC } ?: 20
            val span = max(weekMax - weekMin, 1).toFloat()

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                sf.weekly.forEach { day ->
                    val leftFrac = ((day.lowC - weekMin) / span).coerceIn(0f, 0.9f)
                    val widthFrac = max((day.highC - day.lowC) / span, 0.14f)
                    val endPad = max(0f, 1f - min(1f, leftFrac + widthFrac))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = day.day,
                            modifier = Modifier.width(30.dp),
                            fontSize = 7.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = TvPalette.TextPrimary,
                            maxLines = 1,
                            softWrap = false
                        )
                        Box(modifier = Modifier.width(13.dp), contentAlignment = Alignment.Center) {
                            WeatherVectorIcon(icon = day.icon, size = 10.5.dp)
                        }
                        Text(
                            text = "${day.lowC}°",
                            modifier = Modifier.width(20.dp),
                            textAlign = TextAlign.End,
                            maxLines = 1,
                            softWrap = false,
                            style = TextStyle(
                                fontSize = 7.5.sp,
                                fontWeight = FontWeight.Medium,
                                fontFeatureSettings = "tnum",
                                color = TvPalette.TextMuted
                            )
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(2.5.dp)
                                .clip(CircleShape)
                                .background(Color(0x21FFFFFF))
                        ) {
                            Row(modifier = Modifier.fillMaxWidth().fillMaxHeight()) {
                                if (leftFrac > 0.001f) {
                                    Box(modifier = Modifier.weight(leftFrac))
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(min(widthFrac, 1f - leftFrac))
                                        .fillMaxHeight()
                                        .clip(CircleShape)
                                        .background(
                                            Brush.horizontalGradient(
                                                listOf(Color(0xFF60A5FA), Color(0xFFFBBF24), Color(0xFFF59E0B))
                                            )
                                        )
                                )
                                if (endPad > 0.001f) {
                                    Box(modifier = Modifier.weight(endPad))
                                }
                            }
                        }
                        Text(
                            text = "${day.highC}°",
                            modifier = Modifier.width(20.dp),
                            textAlign = TextAlign.End,
                            maxLines = 1,
                            softWrap = false,
                            style = TextStyle(
                                fontSize = 7.5.sp,
                                fontWeight = FontWeight.Medium,
                                fontFeatureSettings = "tnum",
                                color = TvPalette.TextPrimary
                            )
                        )
                    }
                }
            }
        }

        // Palisades Tahoe Compact Snow Card (Click / Center opens Snow Detail Modal)
        var focused by remember { mutableStateOf(false) }
        val palShape = RoundedCornerShape(12.dp)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .tvFocusGlow(focused = focused, shape = palShape, glowColor = Color(0x4038BDF8), elevation = 12.dp)
                .clip(palShape)
                .background(if (focused) Color(0x881C2432) else TvPalette.GlassBg)
                .border(
                    BorderStroke(1.dp, if (focused) Color(0xCCFFFFFF) else TvPalette.GlassBorder),
                    palShape
                )
                .focusRequester(palisadesFocusRequester)
                .onFocusChanged {
                    if (it.isFocused && !focused) playFocusSound()
                    focused = it.isFocused
                }
                .onPreviewKeyEvent { event ->
                    if (event.type == KeyEventType.KeyDown) {
                        when (event.key) {
                            Key.DirectionUp -> {
                                runCatching { sfFocusRequester.requestFocus() }
                                true
                            }
                            Key.DirectionDown -> {
                                onMoveDownFromPalisades()
                                true
                            }
                            Key.DirectionLeft -> {
                                onMoveLeftFromWeather()
                                true
                            }
                            else -> false
                        }
                    } else {
                        false
                    }
                }
                .focusable()
                .clickable(onClick = onPalisadesClick)
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    MountainIcon(modifier = Modifier.size(9.dp))
                    Text(
                        text = "Palisades Tahoe",
                        fontSize = 8.25.sp,
                        fontWeight = FontWeight.Medium,
                        color = TvPalette.TextPrimary,
                        maxLines = 1,
                        softWrap = false
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(4.dp)
                            .clip(CircleShape)
                            .background(
                                when (palisades.dotType) {
                                    SnowStatusDot.POWDER -> Color(0xFF38BDF8)
                                    SnowStatusDot.STORM -> Color(0xFF60A5FA)
                                    SnowStatusDot.GROOMED -> Color(0xFF4ADE80)
                                }
                            )
                    )
                    Text(
                        text = palisades.statusLabel,
                        fontSize = 7.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xDBFFFFFF),
                        maxLines = 1,
                        softWrap = false
                    )
                    Text(
                        text = "›",
                        fontSize = 8.sp,
                        color = if (focused) Color.White else Color(0x7AFFFFFF)
                    )
                }
            }

            HorizontalDivider(color = Color(0x1AFFFFFF))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                SnowMetricCell("24h", WeatherParser.formatInches(palisades.snow24In))
                SnowMetricCell("48h", WeatherParser.formatInches(palisades.snow48In))
                SnowMetricCell("7-Day", WeatherParser.formatInches(palisades.snow7dIn))
                SnowMetricCell("Summit", "${palisades.summitTempC}°")
            }

            HorizontalDivider(color = Color(0x16FFFFFF))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                SnowMetricCell("Base", palisades.snowpack.base, valueSize = 9.75.sp)
                SnowMetricCell("Mid-Mountain", palisades.snowpack.midMountain, valueSize = 9.75.sp)
                SnowMetricCell("Summit", palisades.snowpack.summit, valueSize = 9.75.sp)
            }
        }
    }
}

@Composable
private fun SnowMetricCell(label: String, value: String, valueSize: TextUnit = 11.sp) {
    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
        Text(
            text = label,
            fontSize = 6.25.sp,
            fontWeight = FontWeight.Medium,
            color = TvPalette.TextMuted,
            maxLines = 1,
            softWrap = false
        )
        Text(
            text = value,
            maxLines = 1,
            softWrap = false,
            style = TextStyle(
                fontSize = valueSize,
                fontWeight = FontWeight.Medium,
                fontFeatureSettings = "tnum",
                color = TvPalette.TextPrimary
            )
        )
    }
}

@Composable
private fun MountainIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w * 0.33f, h * 0.14f)
            lineTo(w * 0.50f, h * 0.46f)
            lineTo(w * 0.70f, h * 0.25f)
            lineTo(w * 0.92f, h * 0.86f)
            lineTo(w * 0.08f, h * 0.86f)
            close()
        }
        drawPath(
            path = path,
            color = Color(0xDBFFFFFF),
            style = Stroke(width = w * 0.09f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

@Composable
fun WeatherVectorIcon(icon: WeatherIconType, size: Dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        when (icon) {
            WeatherIconType.SUN -> {
                drawCircle(color = Color(0xFFFBBF24), radius = w * 0.24f)
                val rayLen = w * 0.10f
                val rOut = w * 0.44f
                val offsets = listOf(
                    Offset(w / 2f, h / 2f - rOut) to Offset(w / 2f, h / 2f - rOut + rayLen),
                    Offset(w / 2f, h / 2f + rOut - rayLen) to Offset(w / 2f, h / 2f + rOut),
                    Offset(w / 2f - rOut, h / 2f) to Offset(w / 2f - rOut + rayLen, h / 2f),
                    Offset(w / 2f + rOut - rayLen, h / 2f) to Offset(w / 2f + rOut, h / 2f)
                )
                offsets.forEach { (a, b) ->
                    drawLine(Color(0xFFFBBF24), a, b, strokeWidth = w * 0.08f, cap = StrokeCap.Round)
                }
            }

            WeatherIconType.MOON -> {
                drawCircle(color = Color(0xFFE2E8F0), radius = w * 0.32f, center = Offset(w * 0.48f, h * 0.52f))
                drawCircle(color = Color(0xFF151C28), radius = w * 0.26f, center = Offset(w * 0.62f, h * 0.40f))
            }

            WeatherIconType.PARTLY_DAY -> {
                drawCircle(color = Color(0xFFFBBF24), radius = w * 0.18f, center = Offset(w * 0.65f, h * 0.36f))
                drawCircle(color = Color(0xEBECEFF5), radius = w * 0.20f, center = Offset(w * 0.44f, h * 0.58f))
                drawCircle(color = Color(0xEBECEFF5), radius = w * 0.16f, center = Offset(w * 0.60f, h * 0.62f))
                drawCircle(color = Color(0xEBECEFF5), radius = w * 0.15f, center = Offset(w * 0.31f, h * 0.63f))
            }

            WeatherIconType.PARTLY_NIGHT -> {
                drawCircle(color = Color(0xFFCBD5E1), radius = w * 0.18f, center = Offset(w * 0.66f, h * 0.36f))
                drawCircle(color = Color(0xE0E2E8F0), radius = w * 0.20f, center = Offset(w * 0.44f, h * 0.60f))
                drawCircle(color = Color(0xE0E2E8F0), radius = w * 0.16f, center = Offset(w * 0.60f, h * 0.64f))
                drawCircle(color = Color(0xE0E2E8F0), radius = w * 0.15f, center = Offset(w * 0.30f, h * 0.65f))
            }

            WeatherIconType.FOG -> {
                listOf(0.36f, 0.54f, 0.72f).forEach { y ->
                    drawLine(
                        color = Color(0xD6FFFFFF),
                        start = Offset(w * 0.16f, h * y),
                        end = Offset(w * 0.84f, h * y),
                        strokeWidth = w * 0.085f,
                        cap = StrokeCap.Round
                    )
                }
            }

            WeatherIconType.RAIN -> {
                drawCircle(color = Color(0xE6FFFFFF), radius = w * 0.19f, center = Offset(w * 0.45f, h * 0.44f))
                drawCircle(color = Color(0xE6FFFFFF), radius = w * 0.15f, center = Offset(w * 0.62f, h * 0.48f))
                drawCircle(color = Color(0xE6FFFFFF), radius = w * 0.15f, center = Offset(w * 0.32f, h * 0.49f))
                listOf(0.36f, 0.52f, 0.68f).forEach { x ->
                    drawLine(
                        color = Color(0xFF60A5FA),
                        start = Offset(w * x, h * 0.70f),
                        end = Offset(w * (x - 0.05f), h * 0.86f),
                        strokeWidth = w * 0.075f,
                        cap = StrokeCap.Round
                    )
                }
            }

            WeatherIconType.SNOW -> {
                drawCircle(color = Color(0xEBFFFFFF), radius = w * 0.19f, center = Offset(w * 0.46f, h * 0.43f))
                drawCircle(color = Color(0xEBFFFFFF), radius = w * 0.15f, center = Offset(w * 0.63f, h * 0.47f))
                drawCircle(color = Color(0xEBFFFFFF), radius = w * 0.15f, center = Offset(w * 0.31f, h * 0.48f))
                listOf(0.35f to 0.76f, 0.52f to 0.82f, 0.68f to 0.74f).forEach { (x, y) ->
                    drawCircle(color = Color(0xFFBAE6FD), radius = w * 0.06f, center = Offset(w * x, h * y))
                }
            }

            WeatherIconType.CLOUD -> {
                drawCircle(color = Color(0xE6FFFFFF), radius = w * 0.21f, center = Offset(w * 0.46f, h * 0.50f))
                drawCircle(color = Color(0xE6FFFFFF), radius = w * 0.17f, center = Offset(w * 0.64f, h * 0.55f))
                drawCircle(color = Color(0xE6FFFFFF), radius = w * 0.16f, center = Offset(w * 0.31f, h * 0.56f))
            }
        }
    }
}
