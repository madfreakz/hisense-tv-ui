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
                .width(310.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xD9121720))
                .border(1.dp, Color(0x29FFFFFF), RoundedCornerShape(16.dp))
                .clickable(enabled = false) {}
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Palisades Tahoe · 5-Day Snow",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.2).sp,
                    color = Color(0xF5FFFFFF)
                )
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color(0x2938BDF8))
                        .border(1.dp, Color(0x4D7DD3FC), CircleShape)
                        .padding(horizontal = 7.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "${WeatherParser.formatInches(total5Day)} Total",
                        style = TextStyle(
                            fontSize = 7.25.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFeatureSettings = "tnum",
                            color = Color(0xFFBAE6FD)
                        )
                    )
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
