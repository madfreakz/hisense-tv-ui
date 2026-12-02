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
import androidx.compose.material3.HorizontalDivider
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
import com.livingroom.tvlauncher.data.SfWeatherState
import com.livingroom.tvlauncher.ui.theme.TvPalette
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

@Composable
fun SfWeatherModal(
    sf: SfWeatherState,
    onDismiss: () -> Unit
) {
    val dialogFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        runCatching { dialogFocus.requestFocus() }
    }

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
                .width(386.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xE3111620))
                .border(1.dp, Color(0x29FFFFFF), RoundedCornerShape(16.dp))
                .clickable(enabled = false) {}
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(11.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Text(
                            text = "San Francisco",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TvPalette.TextPrimary,
                            maxLines = 1,
                            softWrap = false
                        )
                        Text(
                            text = sf.conditionLabel,
                            fontSize = 8.5.sp,
                            color = TvPalette.TextSecondary,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "${sf.tempC}°C",
                            maxLines = 1,
                            softWrap = false,
                            style = TextStyle(
                                fontSize = 30.sp,
                                fontWeight = FontWeight.Light,
                                letterSpacing = (-1.1).sp,
                                fontFeatureSettings = "tnum",
                                color = TvPalette.TextPrimary
                            )
                        )
                        Text(
                            text = "H:${sf.highC}°   L:${sf.lowC}°",
                            modifier = Modifier.padding(bottom = 5.dp),
                            maxLines = 1,
                            softWrap = false,
                            style = TextStyle(
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.Medium,
                                fontFeatureSettings = "tnum",
                                color = TvPalette.TextSecondary
                            )
                        )
                    }
                }

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    WeatherVectorIcon(icon = sf.icon, size = 24.dp)
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color(0x2438BDF8))
                            .border(1.dp, Color(0x477DD3FC), CircleShape)
                            .padding(horizontal = 7.dp, vertical = 2.5.dp)
                    ) {
                        Text(
                            text = "UV ${sf.uvIndexMax.roundToInt()}",
                            maxLines = 1,
                            softWrap = false,
                            style = TextStyle(
                                fontSize = 7.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFeatureSettings = "tnum",
                                color = Color(0xFFBAE6FD)
                            )
                        )
                    }
                }
            }

            Text(
                text = sf.outlook,
                fontSize = 8.sp,
                lineHeight = 11.sp,
                color = Color(0xCCFFFFFF)
            )

            // 4-Column Detail Metrics
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0x14FFFFFF))
                    .border(1.dp, Color(0x1AFFFFFF), RoundedCornerShape(10.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                WeatherDetailStat("Feels Like", "${sf.feelsLikeC}°")
                WeatherDetailStat("Humidity", "${sf.humidityPct}%")
                WeatherDetailStat("Wind", "${sf.windMph} mph")
                WeatherDetailStat("Sun", "${sf.sunriseLabel} / ${sf.sunsetLabel}")
            }

            HorizontalDivider(color = Color(0x1CFFFFFF))

            // Expanded Hourly Strip (up to 8 slots)
            val hourlySlots = (if (sf.extendedHourly.isNotEmpty()) sf.extendedHourly else sf.hourly).take(8)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                hourlySlots.forEach { slot ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.5.dp)
                    ) {
                        Text(
                            text = slot.label,
                            fontSize = 6.75.sp,
                            fontWeight = FontWeight.Medium,
                            color = TvPalette.TextSecondary,
                            maxLines = 1,
                            softWrap = false
                        )
                        WeatherVectorIcon(icon = slot.icon, size = 11.5.dp)
                        Text(
                            text = "${slot.tempC}°",
                            maxLines = 1,
                            softWrap = false,
                            style = TextStyle(
                                fontSize = 8.25.sp,
                                fontWeight = FontWeight.Medium,
                                fontFeatureSettings = "tnum",
                                color = TvPalette.TextPrimary
                            )
                        )
                        if (slot.precipProb >= 15) {
                            Text(
                                text = "${slot.precipProb}%",
                                maxLines = 1,
                                softWrap = false,
                                style = TextStyle(
                                    fontSize = 6.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    fontFeatureSettings = "tnum",
                                    color = Color(0xFF7DD3FC)
                                )
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = Color(0x1CFFFFFF))

            // 7-Day Weekly Breakdown
            val weekMin = sf.weekly.minOfOrNull { it.lowC } ?: 5
            val weekMax = sf.weekly.maxOfOrNull { it.highC } ?: 20
            val span = max(weekMax - weekMin, 1).toFloat()

            Column(verticalArrangement = Arrangement.spacedBy(4.5.dp)) {
                sf.weekly.forEach { day ->
                    val leftFrac = ((day.lowC - weekMin) / span).coerceIn(0f, 0.9f)
                    val widthFrac = max((day.highC - day.lowC) / span, 0.14f)
                    val endPad = max(0f, 1f - min(1f, leftFrac + widthFrac))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = day.day,
                            modifier = Modifier.width(34.dp),
                            fontSize = 8.5.sp,
                            fontWeight = if (day.day == "Today") FontWeight.SemiBold else FontWeight.Medium,
                            color = TvPalette.TextPrimary,
                            maxLines = 1,
                            softWrap = false
                        )
                        Box(modifier = Modifier.width(14.dp), contentAlignment = Alignment.Center) {
                            WeatherVectorIcon(icon = day.icon, size = 11.dp)
                        }
                        Text(
                            text = if (day.precipProb >= 15) "${day.precipProb}%" else "",
                            modifier = Modifier.width(24.dp),
                            textAlign = TextAlign.End,
                            maxLines = 1,
                            softWrap = false,
                            style = TextStyle(
                                fontSize = 7.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFeatureSettings = "tnum",
                                color = Color(0xFF7DD3FC)
                            )
                        )
                        Text(
                            text = "${day.lowC}°",
                            modifier = Modifier.width(22.dp),
                            textAlign = TextAlign.End,
                            maxLines = 1,
                            softWrap = false,
                            style = TextStyle(
                                fontSize = 8.25.sp,
                                fontWeight = FontWeight.Medium,
                                fontFeatureSettings = "tnum",
                                color = TvPalette.TextMuted
                            )
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(3.5.dp)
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
                            modifier = Modifier.width(22.dp),
                            textAlign = TextAlign.End,
                            maxLines = 1,
                            softWrap = false,
                            style = TextStyle(
                                fontSize = 8.25.sp,
                                fontWeight = FontWeight.Medium,
                                fontFeatureSettings = "tnum",
                                color = TvPalette.TextPrimary
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WeatherDetailStat(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            fontSize = 6.5.sp,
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
                fontSize = 8.5.sp,
                fontWeight = FontWeight.SemiBold,
                fontFeatureSettings = "tnum",
                color = TvPalette.TextPrimary
            )
        )
    }
}
