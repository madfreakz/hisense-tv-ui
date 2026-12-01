package com.livingroom.tvlauncher.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.livingroom.tvlauncher.data.BackdropAsset
import com.livingroom.tvlauncher.data.SolarPhase
import com.livingroom.tvlauncher.ui.theme.TvPalette

@Composable
fun BackdropLayer(
    activeBackdrop: BackdropAsset?,
    solarPhase: SolarPhase,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val brightness by animateFloatAsState(
        targetValue = when (solarPhase) {
            SolarPhase.DAY -> 1.0f
            SolarPhase.SUNSET -> 0.88f
            SolarPhase.NIGHT -> 0.72f
        },
        animationSpec = tween(durationMillis = 1200),
        label = "solarBrightness"
    )

    val topScrim by animateColorAsState(
        targetValue = when (solarPhase) {
            SolarPhase.DAY -> Color(0x5206090E)
            SolarPhase.SUNSET -> Color(0x61100A0E)
            SolarPhase.NIGHT -> Color(0x8004060A)
        },
        animationSpec = tween(durationMillis = 1200),
        label = "topScrim"
    )

    val bottomScrim by animateColorAsState(
        targetValue = when (solarPhase) {
            SolarPhase.DAY -> Color(0xCF05070B)
            SolarPhase.SUNSET -> Color(0xDB04060A)
            SolarPhase.NIGHT -> Color(0xE6030508)
        },
        animationSpec = tween(durationMillis = 1200),
        label = "bottomScrim"
    )

    val matrix = ColorMatrix().apply { setToScale(brightness, brightness, brightness, 1f) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(TvPalette.BgBase)
    ) {
        Crossfade(
            targetState = activeBackdrop,
            animationSpec = tween(durationMillis = 1150),
            label = "backdropCrossfade"
        ) { asset ->
            if (asset != null) {
                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(asset.coilModel)
                        .crossfade(false)
                        .allowHardware(true)
                        .build(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    colorFilter = ColorFilter.colorMatrix(matrix),
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF0B1526), Color(0xFF1B2D48), Color(0xFF0A0E16))
                            )
                        )
                )
            }
        }

        // Dual-stop Mini-LED scrim keeping mid-sky luminous and bottom tiles readable
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to topScrim,
                        0.32f to Color(0x1406090E),
                        0.58f to Color(0x1206090E),
                        0.84f to bottomScrim.copy(alpha = bottomScrim.alpha * 0.72f),
                        1.0f to bottomScrim
                    )
                )
        )
    }
}
