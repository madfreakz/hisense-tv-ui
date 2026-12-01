package com.livingroom.tvlauncher.ui.components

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.livingroom.tvlauncher.data.PalisadesState
import com.livingroom.tvlauncher.data.WeatherIconType
import com.livingroom.tvlauncher.data.WeatherParser
import kotlin.math.max

@Composable
fun PalisadesSnowModal(
    palisades: PalisadesState,
    onDismiss: () -> Unit
) {
    val dialogFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        runCatching { dialogFocus.requestFocus() }
    }

    val total5Day = palisades.fiveDay.sumOf { it.inches }
    val maxDay = max(palisades.fiveDay.maxOfOrNull { it.inches } ?: 1.0, 1.0)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x8805070B))
            .clickable(onClick = onDismiss)
            .focusRequester(dialogFocus)
            .onPreviewKeyEvent { event ->
                if (event.type == KeyEventType.KeyDown &&
                    (event.key == Key.Back || event.key == Key.Escape || event.key == Key.DirectionCenter || event.key == Key.Enter)
                ) {
                    onDismiss()
                    true
                } else {
                    false
                }
            }
            .focusable(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .width(340.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xE3111620))
                .border(1.dp, Color(0x29FFFFFF), RoundedCornerShape(16.dp))
                .clickable(enabled = false) {}
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(11.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Palisades Tahoe · Snow Report",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = (-0.2).sp,
                        color = Color(0xF5FFFFFF),
                        maxLines = 1,
                        softWrap = false
                    )
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color(0x2938BDF8))
                            .border(1.dp, Color(0x4D7DD3FC), CircleShape)
                            .padding(horizontal = 7.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "${WeatherParser.formatInches(total5Day)} 5-Day",
                            maxLines = 1,
                            softWrap = false,
                            style = TextStyle(
                                fontSize = 7.25.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFeatureSettings = "tnum",
                                color = Color(0xFFBAE6FD)
                            )
                        )
                    }
                }
                if (!palisades.snowpack.surfaceConditions.isNullOrBlank()) {
                    Text(
                        text = palisades.snowpack.surfaceConditions,
                        fontSize = 7.5.sp,
                        color = Color(0xA6FFFFFF),
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            // Live Snowpack & Forecast Summary Strip
            val pack = palisades.snowpack
            val hasOperationsData = pack.openLifts != null ||
                pack.openTrails != null ||
                pack.seasonTotal != null ||
                pack.summitWindMph != null

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0x14FFFFFF))
                    .border(1.dp, Color(0x1AFFFFFF), RoundedCornerShape(10.dp))
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    PalisadesStatCell("Base (6,200')", pack.base)
                    PalisadesStatCell("Mid-Mountain (8,000')", pack.midMountain)
                    PalisadesStatCell("Summit (8,700')", pack.summit)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    PalisadesStatCell("24h Snow", WeatherParser.formatInches(palisades.snow24In))
                    PalisadesStatCell("48h Snow", WeatherParser.formatInches(palisades.snow48In))
                    PalisadesStatCell("7-Day", WeatherParser.formatInches(palisades.snow7dIn))
                    PalisadesStatCell("Summit Temp", "${palisades.summitTempC}°C")
                }
                if (hasOperationsData) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        if (pack.openLifts != null && pack.totalLifts != null) {
                            PalisadesStatCell("Lifts Open", "${pack.openLifts} / ${pack.totalLifts}")
                        }
                        if (pack.openTrails != null && pack.totalTrails != null) {
                            PalisadesStatCell("Trails Open", "${pack.openTrails} / ${pack.totalTrails}")
                        }
                        if (!pack.seasonTotal.isNullOrBlank()) {
                            PalisadesStatCell("Season Total", pack.seasonTotal)
                        }
                        if (pack.summitWindMph != null) {
                            val gust = pack.summitGustMph
                            val windStr = if (gust != null && gust > pack.summitWindMph) {
                                "${pack.summitWindMph} G${gust} mph"
                            } else {
                                "${pack.summitWindMph} mph"
                            }
                            PalisadesStatCell("Summit Wind", windStr)
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                palisades.fiveDay.forEach { day ->
                    val frac = if (day.inches > 0.0) {
                        ((day.inches / maxDay).toFloat()).coerceIn(0.08f, 1f)
                    } else {
                        0f
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = day.day,
                            modifier = Modifier.width(37.dp),
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xF5FFFFFF)
                        )
                        WeatherVectorIcon(
                            icon = if (day.inches > 0.0) WeatherIconType.SNOW else WeatherIconType.SUN,
                            size = 11.dp
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(5.dp)
                                .clip(CircleShape)
                                .background(Color(0x1AFFFFFF))
                        ) {
                            if (frac > 0f) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(frac)
                                        .fillMaxHeight()
                                        .clip(CircleShape)
                                        .background(
                                            Brush.horizontalGradient(
                                                listOf(Color(0xFF38BDF8), Color(0xFFBAE6FD))
                                            )
                                        )
                                )
                            }
                        }
                        Text(
                            text = WeatherParser.formatInches(day.inches),
                            modifier = Modifier.width(32.dp),
                            textAlign = TextAlign.End,
                            style = TextStyle(
                                fontSize = 9.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFeatureSettings = "tnum",
                                color = Color(0xF5FFFFFF)
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PalisadesStatCell(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            fontSize = 6.25.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0x80FFFFFF),
            maxLines = 1,
            softWrap = false
        )
        Text(
            text = value,
            maxLines = 1,
            softWrap = false,
            style = TextStyle(
                fontSize = 9.sp,
                fontWeight = FontWeight.SemiBold,
                fontFeatureSettings = "tnum",
                color = Color(0xF5FFFFFF)
            )
        )
    }
}
