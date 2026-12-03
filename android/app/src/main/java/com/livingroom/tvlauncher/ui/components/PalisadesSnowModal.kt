package com.livingroom.tvlauncher.ui.components

import androidx.activity.compose.BackHandler
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.hls.HlsMediaSource
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.livingroom.tvlauncher.data.PalisadesState
import com.livingroom.tvlauncher.data.PalisadesWebcamRepository
import com.livingroom.tvlauncher.data.WeatherIconType
import com.livingroom.tvlauncher.data.WeatherParser
import kotlinx.coroutines.delay
import kotlin.math.max

@OptIn(UnstableApi::class)
@Composable
fun PalisadesSnowModal(
    palisades: PalisadesState,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val playFocusSound = rememberFocusClickSound()
    val dialogFocus = remember { FocusRequester() }

    val webcams = remember { PalisadesWebcamRepository.webcams }
    var activeCamIdx by remember { mutableIntStateOf(0) }
    var streamNonce by remember { mutableIntStateOf(0) }
    var posterNonce by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var videoReady by remember { mutableStateOf(false) }
    var fullscreenWebcam by remember { mutableStateOf(false) }
    var fullscreenHudVisible by remember { mutableStateOf(true) }

    val exoPlayer = remember {
        ExoPlayer.Builder(context).build().apply {
            volume = 0f
            playWhenReady = true
        }
    }

    DisposableEffect(Unit) {
        val listener = object : Player.Listener {
            override fun onRenderedFirstFrame() {
                videoReady = true
            }

            override fun onPlayerError(error: PlaybackException) {
                videoReady = false
            }
        }
        exoPlayer.addListener(listener)
        onDispose {
            exoPlayer.removeListener(listener)
            exoPlayer.release()
        }
    }

    LaunchedEffect(Unit) {
        runCatching { dialogFocus.requestFocus() }
    }

    BackHandler(enabled = fullscreenWebcam) {
        playFocusSound()
        fullscreenWebcam = false
        fullscreenHudVisible = true
    }

    val activeCam = webcams[activeCamIdx]

    // Resolve and stream live 1080p HLS for the selected camera (instant snapshot remains underneath on error/timeout)
    LaunchedEffect(activeCam.oid, streamNonce) {
        videoReady = false
        exoPlayer.stop()
        val hlsUrl = PalisadesWebcamRepository.resolveLiveHlsUrl(activeCam.oid)
        if (hlsUrl != null) {
            val dataSourceFactory = DefaultHttpDataSource.Factory()
                .setUserAgent("Mozilla/5.0")
                .setDefaultRequestProperties(
                    mapOf("Referer" to PalisadesWebcamRepository.embedReferer(activeCam.oid))
                )
            val source = HlsMediaSource.Factory(dataSourceFactory)
                .createMediaSource(MediaItem.fromUri(hlsUrl))
            exoPlayer.setMediaSource(source)
            exoPlayer.prepare()
            exoPlayer.play()
        }
    }

    // Renew Ozolio's 5-minute live stream session before expiry while modal stays open
    LaunchedEffect(activeCam.oid) {
        while (true) {
            delay(270_000L)
            streamNonce++
        }
    }

    // Refresh fallback snapshot every 45s if live video is not active
    LaunchedEffect(activeCam.oid, videoReady) {
        if (!videoReady) {
            while (true) {
                delay(45_000L)
                posterNonce = System.currentTimeMillis()
            }
        }
    }

    val total5Day = palisades.fiveDay.sumOf { it.inches }
    val maxDay = max(palisades.fiveDay.maxOfOrNull { it.inches } ?: 1.0, 1.0)
    val pack = palisades.snowpack

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(if (fullscreenWebcam) Color.Black else Color(0x8805070B))
            .pointerInput(Unit) {
                detectTapGestures {
                    if (!fullscreenWebcam) onDismiss()
                }
            }
            .focusRequester(dialogFocus)
            .onPreviewKeyEvent { event ->
                if (event.type == KeyEventType.KeyDown) {
                    when (event.key) {
                        Key.DirectionLeft -> {
                            playFocusSound()
                            activeCamIdx = (activeCamIdx - 1 + webcams.size) % webcams.size
                            posterNonce = System.currentTimeMillis()
                            true
                        }
                        Key.DirectionRight -> {
                            playFocusSound()
                            activeCamIdx = (activeCamIdx + 1) % webcams.size
                            posterNonce = System.currentTimeMillis()
                            true
                        }
                        Key.DirectionCenter, Key.Enter -> {
                            playFocusSound()
                            if (fullscreenWebcam) {
                                fullscreenHudVisible = !fullscreenHudVisible
                            } else {
                                fullscreenWebcam = true
                                fullscreenHudVisible = true
                            }
                            true
                        }
                        Key.Back, Key.Escape -> {
                            if (fullscreenWebcam) {
                                playFocusSound()
                                fullscreenWebcam = false
                                fullscreenHudVisible = true
                            } else {
                                onDismiss()
                            }
                            true
                        }
                        else -> false
                    }
                } else {
                    false
                }
            }
            .focusable(),
        contentAlignment = Alignment.Center
    ) {
        val modalModifier = if (fullscreenWebcam) {
            Modifier
                .fillMaxSize()
                .background(Color.Black)
        } else {
            Modifier
                .width(790.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xE6111620))
                .border(1.dp, Color(0x29FFFFFF), RoundedCornerShape(16.dp))
                .pointerInput(Unit) { detectTapGestures {} }
                .padding(horizontal = 20.dp, vertical = 18.dp)
        }

        Column(
            modifier = modalModifier,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = if (fullscreenWebcam) Modifier.fillMaxSize() else Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(if (fullscreenWebcam) 0.dp else 18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!fullscreenWebcam) {
                    // Left Column (38%): Decluttered 3-Band Snow Report
                    Column(
                        modifier = Modifier.weight(0.38f),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Palisades Tahoe",
                                    fontSize = 14.sp,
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
                                        .padding(horizontal = 7.dp, vertical = 2.5.dp)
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
                            val statusSummary = listOfNotNull(
                                pack.surfaceConditions?.replace("Conditions", "", ignoreCase = true)?.trim()?.takeIf { it.isNotEmpty() },
                                "${palisades.summitTempC}°C Summit",
                                pack.summitWindMph?.let { "Wind $it mph" }
                            ).joinToString(" · ")
                            Text(
                                text = statusSummary,
                                fontSize = 7.5.sp,
                                color = Color(0xB8FFFFFF),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        // Symmetrical 2x3 Key Stats
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(11.dp))
                                .background(Color(0x14FFFFFF))
                                .border(1.dp, Color(0x1AFFFFFF), RoundedCornerShape(11.dp))
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(modifier = Modifier.fillMaxWidth()) {
                                PalisadesStatCell("Base", pack.base, modifier = Modifier.weight(1f))
                                PalisadesStatCell("Mid", pack.midMountain, modifier = Modifier.weight(1f))
                                PalisadesStatCell("Summit", pack.summit, modifier = Modifier.weight(1f))
                            }
                            Row(modifier = Modifier.fillMaxWidth()) {
                                val liftsStr = if (pack.openLifts != null && pack.totalLifts != null) {
                                    "${pack.openLifts} / ${pack.totalLifts}"
                                } else {
                                    "--"
                                }
                                val trailsStr = if (pack.openTrails != null && pack.totalTrails != null) {
                                    "${pack.openTrails} / ${pack.totalTrails}"
                                } else {
                                    "--"
                                }
                                PalisadesStatCell("Lifts", liftsStr, modifier = Modifier.weight(1f))
                                PalisadesStatCell("Trails", trailsStr, modifier = Modifier.weight(1f))
                                PalisadesStatCell("24h Snow", WeatherParser.formatInches(palisades.snow24In), modifier = Modifier.weight(1f))
                            }
                        }

                        // 5-Day Snowfall Bars
                        Column(verticalArrangement = Arrangement.spacedBy(7.5.dp)) {
                            palisades.fiveDay.forEach { day ->
                                val frac = if (day.inches > 0.0) {
                                    ((day.inches / maxDay).toFloat()).coerceIn(0.08f, 1f)
                                } else {
                                    0f
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(15.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = day.day,
                                        modifier = Modifier.width(34.dp),
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color(0xF5FFFFFF),
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                    WeatherVectorIcon(
                                        icon = if (day.inches > 0.0) WeatherIconType.SNOW else WeatherIconType.SUN,
                                        size = 10.5.dp
                                    )
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(4.5.dp)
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
                                        modifier = Modifier.width(28.dp),
                                        textAlign = TextAlign.End,
                                        maxLines = 1,
                                        softWrap = false,
                                        style = TextStyle(
                                            fontSize = 8.75.sp,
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

                // Right Column (62% in split, 100% in fullscreen): keeps live ExoPlayer / PlayerView mounted seamlessly
                key("webcamColumn") {
                    Column(
                        modifier = if (fullscreenWebcam) {
                            Modifier.fillMaxSize()
                        } else {
                            Modifier.weight(0.62f)
                        },
                        verticalArrangement = Arrangement.spacedBy(if (fullscreenWebcam) 0.dp else 8.dp)
                    ) {
                        val camShape = RoundedCornerShape(12.dp)
                        val stageModifier = if (fullscreenWebcam) {
                            Modifier
                                .fillMaxSize()
                                .background(Color.Black)
                        } else {
                            Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f)
                                .clip(camShape)
                                .background(Color(0xFF0C111B))
                                .border(1.dp, Color(0xB8FFFFFF), camShape)
                        }

                        Box(
                            modifier = stageModifier.pointerInput(Unit) {
                                detectTapGestures {
                                    playFocusSound()
                                    if (fullscreenWebcam) {
                                        fullscreenHudVisible = !fullscreenHudVisible
                                    } else {
                                        fullscreenWebcam = true
                                        fullscreenHudVisible = true
                                    }
                                }
                            }
                        ) {
                            // Instant 1080p snapshot layer (also serves as fallback)
                            AsyncImage(
                                model = ImageRequest.Builder(context)
                                    .data(PalisadesWebcamRepository.posterUrl(activeCam.oid, posterNonce))
                                    .crossfade(true)
                                    .build(),
                                contentDescription = activeCam.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )

                            // Native Media3 1080p HLS video stream layer
                            AndroidView(
                                factory = { ctx ->
                                    PlayerView(ctx).apply {
                                        useController = false
                                        resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                                        setShutterBackgroundColor(android.graphics.Color.TRANSPARENT)
                                        player = exoPlayer
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxSize()
                                    .alpha(if (videoReady) 1f else 0f)
                            )

                            androidx.compose.animation.AnimatedVisibility(
                                visible = !fullscreenWebcam || fullscreenHudVisible,
                                enter = fadeIn(),
                                exit = fadeOut(),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                val edgePadH = if (fullscreenWebcam) 22.dp else 12.dp
                                val edgePadV = if (fullscreenWebcam) 18.dp else 10.dp
                                Box(modifier = Modifier.fillMaxSize()) {
                                    // Legibility scrims
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(if (fullscreenWebcam) 64.dp else 46.dp)
                                            .align(Alignment.TopCenter)
                                            .background(
                                                Brush.verticalGradient(
                                                    listOf(Color(0xA606090E), Color.Transparent)
                                                )
                                            )
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(if (fullscreenWebcam) 78.dp else 58.dp)
                                            .align(Alignment.BottomCenter)
                                            .background(
                                                Brush.verticalGradient(
                                                    listOf(Color.Transparent, Color(0xCC06090E))
                                                )
                                            )
                                    )

                                    // Top Badges: LIVE pill + camera index
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .align(Alignment.TopCenter)
                                            .padding(horizontal = edgePadH, vertical = edgePadV),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .background(Color(0xB30A0E16))
                                                .border(1.dp, Color(0x2EFFFFFF), CircleShape)
                                                .padding(horizontal = 8.dp, vertical = 3.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(5.dp)
                                                    .clip(CircleShape)
                                                    .background(if (videoReady) Color(0xFFEF4444) else Color(0xFF38BDF8))
                                            )
                                            Text(
                                                text = if (videoReady) "LIVE 1080P" else "LIVE CAM",
                                                fontSize = 6.75.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = Color(0xF5FFFFFF),
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }

                                        Box(
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .background(Color(0xB30A0E16))
                                                .border(1.dp, Color(0x2EFFFFFF), CircleShape)
                                                .padding(horizontal = 8.dp, vertical = 3.dp)
                                        ) {
                                            Text(
                                                text = "${activeCamIdx + 1} / ${webcams.size}",
                                                maxLines = 1,
                                                softWrap = false,
                                                style = TextStyle(
                                                    fontSize = 6.75.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontFeatureSettings = "tnum",
                                                    color = Color(0xDBFFFFFF)
                                                )
                                            )
                                        }
                                    }

                                    // Bottom Caption (+ fullscreen dots/hint in bottom-right corner)
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .align(Alignment.BottomCenter)
                                            .padding(horizontal = edgePadH, vertical = edgePadV),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.Bottom
                                    ) {
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Text(
                                                text = activeCam.name,
                                                fontSize = if (fullscreenWebcam) 13.sp else 11.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = Color(0xF5FFFFFF),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = activeCam.meta,
                                                fontSize = if (fullscreenWebcam) 8.5.sp else 7.5.sp,
                                                color = Color(0xCCFFFFFF),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }

                                        if (fullscreenWebcam) {
                                            Column(
                                                horizontalAlignment = Alignment.End,
                                                verticalArrangement = Arrangement.spacedBy(5.dp)
                                            ) {
                                                Row(
                                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    webcams.forEachIndexed { idx, _ ->
                                                        val active = idx == activeCamIdx
                                                        Box(
                                                            modifier = Modifier
                                                                .width(if (active) 16.dp else 5.dp)
                                                                .height(5.dp)
                                                                .clip(CircleShape)
                                                                .background(if (active) Color.White else Color(0x47FFFFFF))
                                                        )
                                                    }
                                                }
                                                Text(
                                                    text = "Left / Right switch · OK HUD · Back split",
                                                    fontSize = 7.sp,
                                                    color = Color(0xB8FFFFFF),
                                                    maxLines = 1,
                                                    softWrap = false
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (!fullscreenWebcam) {
                            // Carousel Dot Indicator + Remote Hint
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    webcams.forEachIndexed { idx, _ ->
                                        val active = idx == activeCamIdx
                                        Box(
                                            modifier = Modifier
                                                .width(if (active) 16.dp else 5.dp)
                                                .height(5.dp)
                                                .clip(CircleShape)
                                                .background(if (active) Color.White else Color(0x47FFFFFF))
                                        )
                                    }
                                }

                                Text(
                                    text = "OK Fullscreen · Left / Right switches webcam · Back closes",
                                    fontSize = 6.75.sp,
                                    color = Color(0x88FFFFFF),
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PalisadesStatCell(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            fontSize = 6.75.sp,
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
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                fontFeatureSettings = "tnum",
                color = Color(0xF5FFFFFF)
            )
        )
    }
}
