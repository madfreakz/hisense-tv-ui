package com.livingroom.tvlauncher.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ClockBlock(
    epochMillis: Long,
    modifier: Modifier = Modifier
) {
    val now = Date(epochMillis)
    val timeStr = SimpleDateFormat("h:mm", Locale.US).format(now)
    val periodStr = SimpleDateFormat("a", Locale.US).format(now).uppercase(Locale.US)
    val metaStr = SimpleDateFormat("EEEE, MMMM d", Locale.US).format(now) + " · San Francisco"

    Column(
        modifier = modifier.padding(top = 2.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = timeStr,
                style = TextStyle(
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.ExtraLight,
                    fontSize = 66.sp,
                    letterSpacing = (-3.0).sp,
                    lineHeight = 61.sp,
                    fontFeatureSettings = "tnum",
                    color = Color(0xF5FFFFFF),
                    shadow = Shadow(
                        color = Color(0x5C000000),
                        offset = Offset(0f, 3f),
                        blurRadius = 18f
                    )
                )
            )
            Text(
                text = periodStr,
                modifier = Modifier.padding(bottom = 8.dp),
                style = TextStyle(
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Light,
                    fontSize = 13.sp,
                    letterSpacing = 0.6.sp,
                    color = Color(0xB8FFFFFF)
                )
            )
        }

        Text(
            text = metaStr,
            modifier = Modifier.padding(start = 2.dp),
            style = TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Normal,
                fontSize = 11.sp,
                letterSpacing = (-0.1).sp,
                color = Color(0xD9FFFFFF),
                shadow = Shadow(
                    color = Color(0x59000000),
                    offset = Offset(0f, 2f),
                    blurRadius = 8f
                )
            )
        )
    }
}
