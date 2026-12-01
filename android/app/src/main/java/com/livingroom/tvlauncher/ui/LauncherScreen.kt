package com.livingroom.tvlauncher.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateIntOffsetAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.livingroom.tvlauncher.data.AppCatalog
import com.livingroom.tvlauncher.data.BackdropAsset
import com.livingroom.tvlauncher.data.BackdropRepository
import com.livingroom.tvlauncher.data.CoreAppId
import com.livingroom.tvlauncher.data.InstalledAppEntry
import com.livingroom.tvlauncher.data.MediaPlaybackObserver
import com.livingroom.tvlauncher.data.PalisadesState
import com.livingroom.tvlauncher.data.SeasonalBackdropDeck
import com.livingroom.tvlauncher.data.SfWeatherState
import com.livingroom.tvlauncher.data.SolarPhase
import com.livingroom.tvlauncher.data.SolarPhaseCalculator
import com.livingroom.tvlauncher.data.TvInputHelper
import com.livingroom.tvlauncher.data.WeatherParser
import com.livingroom.tvlauncher.data.WeatherRepository
import com.livingroom.tvlauncher.ui.components.AllAppsModal
import com.livingroom.tvlauncher.ui.components.BackdropLayer
import com.livingroom.tvlauncher.ui.components.ClockBlock
import com.livingroom.tvlauncher.ui.components.MidBandAppRow
import com.livingroom.tvlauncher.ui.components.PalisadesSnowModal
import com.livingroom.tvlauncher.ui.components.SfWeatherModal
import com.livingroom.tvlauncher.ui.components.SpotifyNowPlayingCard
import com.livingroom.tvlauncher.ui.components.UtilityAction
import com.livingroom.tvlauncher.ui.components.UtilityDrawer
import com.livingroom.tvlauncher.ui.components.WeatherStack
import com.livingroom.tvlauncher.ui.components.WhisperTopHandle
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val PIXEL_SHIFT_STEPS = listOf(
    0 to 0,
    3 to 2,
    -3 to 2,
    -3 to -2,
    3 to -2
)

private const val BACKDROP_ROTATION_INTERVAL_MS = 30_000L

@Composable
fun LauncherScreen() {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val widthPx = constraints.maxWidth.toFloat().coerceAtLeast(1f)
        val heightPx = constraints.maxHeight.toFloat().coerceAtLeast(1f)
        val canvasDensity = remember(widthPx, heightPx) {
            Density(
                density = minOf(widthPx / 960f, heightPx / 540f),
                fontScale = 1f
            )
        }
        CompositionLocalProvider(LocalDensity provides canvasDensity) {
            LauncherCanvas()
        }
    }
}

@Composable
private fun LauncherCanvas() {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()

    val weatherRepo = remember { WeatherRepository(context) }
    val mediaObserver = remember { MediaPlaybackObserver(context) }

    val coreApps = remember { AppCatalog.coreApps }
    val appFocusRequesters = remember { List(coreApps.size) { FocusRequester() } }
    val drawerFocusRequester = remember { FocusRequester() }
    val sfWeatherFocusRequester = remember { FocusRequester() }
    val palisadesFocusRequester = remember { FocusRequester() }
    val spotifyHeaderFocusRequester = remember { FocusRequester() }
    val spotifyPrevFocusRequester = remember { FocusRequester() }
    val spotifyPlayPauseFocusRequester = remember { FocusRequester() }
    val spotifyNextFocusRequester = remember { FocusRequester() }

    val (sfAssets, skiAssets) = remember { BackdropRepository.loadBundledAssets(context) }
    val backdropDeck = remember(sfAssets, skiAssets) {
        SeasonalBackdropDeck(sfAssets = sfAssets, skiAssets = skiAssets)
    }

    var activeBackdrop by remember { mutableStateOf<BackdropAsset?>(null) }
    var lastBackdropSwitchMs by remember { mutableLongStateOf(0L) }
    var solarPhase by remember { mutableStateOf(SolarPhaseCalculator.currentPhase()) }
    var clockEpochMs by remember { mutableLongStateOf(System.currentTimeMillis()) }

    var sfWeather by remember { mutableStateOf<SfWeatherState>(weatherRepo.loadCachedSf()) }
    var palisades by remember {
        mutableStateOf(
            weatherRepo.loadCachedPalisades().copy(snowpack = weatherRepo.loadCachedSnowpack())
        )
    }
    val nowPlaying by mediaObserver.nowPlaying.collectAsState()

    var drawerOpen by remember { mutableStateOf(false) }
    var sfModalOpen by remember { mutableStateOf(false) }
    var snowModalOpen by remember { mutableStateOf(false) }
    var allAppsOpen by remember { mutableStateOf(false) }
    var installedApps by remember { mutableStateOf<List<InstalledAppEntry>>(emptyList()) }

    var toastMessage by remember { mutableStateOf<String?>(null) }
    var pixelShiftIdx by remember { mutableIntStateOf(0) }

    BackHandler(enabled = true) {
        when {
            sfModalOpen -> {
                sfModalOpen = false
                runCatching { sfWeatherFocusRequester.requestFocus() }
            }
            snowModalOpen -> {
                snowModalOpen = false
                runCatching { palisadesFocusRequester.requestFocus() }
            }
            allAppsOpen -> {
                allAppsOpen = false
                runCatching { appFocusRequesters[0].requestFocus() }
            }
            drawerOpen -> {
                drawerOpen = false
                runCatching { sfWeatherFocusRequester.requestFocus() }
            }
        }
    }

    fun showToast(msg: String) {
        scope.launch {
            toastMessage = msg
            delay(2000L)
            if (toastMessage == msg) toastMessage = null
        }
    }

    fun rotateBackdropIfNeeded(force: Boolean) {
        val now = System.currentTimeMillis()
        if (force || activeBackdrop == null || (now - lastBackdropSwitchMs) >= BACKDROP_ROTATION_INTERVAL_MS) {
            val season = SeasonalBackdropDeck.seasonForCalendar()
            activeBackdrop = backdropDeck.next(season)
            lastBackdropSwitchMs = now
        }
    }

    // Initial focus + lifecycle wake observer
    LaunchedEffect(Unit) {
        rotateBackdropIfNeeded(force = true)
        installedApps = AppCatalog.loadAllInstalledApps(context)
        runCatching { appFocusRequesters[2].requestFocus() } // Default focus on center tile (Stremio)
    }

    DisposableEffect(lifecycleOwner) {
        mediaObserver.start()
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                clockEpochMs = System.currentTimeMillis()
                solarPhase = SolarPhaseCalculator.currentPhase(clockEpochMs)
                rotateBackdropIfNeeded(force = false)
                mediaObserver.refreshSessions()
                installedApps = AppCatalog.loadAllInstalledApps(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            mediaObserver.stop()
        }
    }

    // Focus transfer when drawer or modals close/open
    LaunchedEffect(drawerOpen) {
        if (drawerOpen) {
            runCatching { drawerFocusRequester.requestFocus() }
        }
    }

    // Periodic clock and solar luminance tick
    LaunchedEffect(Unit) {
        while (true) {
            delay(15_000L)
            val now = System.currentTimeMillis()
            clockEpochMs = now
            solarPhase = SolarPhaseCalculator.currentPhase(now)
        }
    }

    // Continuous 30-second backdrop rotation loop (SeasonalBackdropDeck reshuffles indefinitely)
    LaunchedEffect(Unit) {
        while (true) {
            val elapsed = System.currentTimeMillis() - lastBackdropSwitchMs
            val waitMs = (BACKDROP_ROTATION_INTERVAL_MS - elapsed)
                .coerceIn(1_000L, BACKDROP_ROTATION_INTERVAL_MS)
            delay(waitMs)
            rotateBackdropIfNeeded(force = false)
        }
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(60_000L)
            if (!drawerOpen && !sfModalOpen && !snowModalOpen && !allAppsOpen) {
                pixelShiftIdx = (pixelShiftIdx + 1) % PIXEL_SHIFT_STEPS.size
            }
        }
    }

    // Spotify real-time progress bar tick while playing or paused
    LaunchedEffect(nowPlaying != null) {
        while (nowPlaying != null) {
            delay(1000L)
            mediaObserver.tickPosition()
        }
    }

    // Live Open-Meteo + Palisades official snowpack refresh every 30 minutes
    LaunchedEffect(Unit) {
        while (true) {
            val liveSf = weatherRepo.fetchLiveSf()
            if (liveSf != null) sfWeather = liveSf
            val livePal = weatherRepo.fetchLivePalisades()
            val livePack = weatherRepo.fetchLiveSnowpack()
            palisades = (livePal ?: palisades).copy(
                snowpack = livePack ?: palisades.snowpack
            )
            delay(30 * 60 * 1000L)
        }
    }

    val anyModalOpen = sfModalOpen || snowModalOpen || allAppsOpen
    val targetOffset = PIXEL_SHIFT_STEPS[pixelShiftIdx]
    val hudOffset by animateIntOffsetAsState(
        targetValue = if (!drawerOpen && !anyModalOpen) {
            IntOffset(targetOffset.first, targetOffset.second)
        } else {
            IntOffset.Zero
        },
        animationSpec = tween(durationMillis = 2000),
        label = "hudPixelShift"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        BackdropLayer(activeBackdrop = activeBackdrop, solarPhase = solarPhase)

        // Foreground HUD (authored in dp for 960dp x 540dp logical TV canvas)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .offset { hudOffset }
                .alpha(if (anyModalOpen) 0.18f else 1f)
                .padding(start = 36.dp, top = 26.dp, end = 36.dp, bottom = 68.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Split: Left Clock + Spotify, Right Apple Weather + Palisades Tahoe
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .padding(end = 22.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    ClockBlock(
                        epochMillis = clockEpochMs,
                        modifier = Modifier.alpha(if (drawerOpen) 0.18f else 1f)
                    )

                    SpotifyNowPlayingCard(
                        nowPlaying = nowPlaying,
                        headerFocusRequester = spotifyHeaderFocusRequester,
                        prevFocusRequester = spotifyPrevFocusRequester,
                        playPauseFocusRequester = spotifyPlayPauseFocusRequester,
                        nextFocusRequester = spotifyNextFocusRequester,
                        onOpenApp = {
                            val activePkg = mediaObserver.activePackageName()
                            val launched = (activePkg != null && AppCatalog.launchPackage(context, activePkg)) ||
                                AppCatalog.launchCoreApp(context, coreApps.first { it.id == CoreAppId.SPOTIFY })
                            if (!launched) showToast("Spotify is not installed")
                        },
                        onPrevious = { mediaObserver.skipToPrevious() },
                        onTogglePlayPause = { mediaObserver.togglePlayPause() },
                        onNext = { mediaObserver.skipToNext() },
                        onMoveUpToDrawer = { drawerOpen = true },
                        onMoveRight = { runCatching { palisadesFocusRequester.requestFocus() } },
                        onMoveDown = { tileIndex ->
                            runCatching { appFocusRequesters[tileIndex.coerceIn(0, appFocusRequesters.lastIndex)].requestFocus() }
                        },
                        modifier = Modifier.padding(bottom = 14.dp)
                    )
                }

                WeatherStack(
                    sf = sfWeather,
                    palisades = palisades,
                    sfFocusRequester = sfWeatherFocusRequester,
                    palisadesFocusRequester = palisadesFocusRequester,
                    onSfClick = {
                        drawerOpen = false
                        allAppsOpen = false
                        snowModalOpen = false
                        sfModalOpen = true
                    },
                    onPalisadesClick = {
                        drawerOpen = false
                        allAppsOpen = false
                        sfModalOpen = false
                        snowModalOpen = true
                    },
                    onMoveUpFromSf = { drawerOpen = true },
                    onMoveLeftFromWeather = {
                        if (nowPlaying != null) {
                            runCatching { spotifyPlayPauseFocusRequester.requestFocus() }
                        }
                    },
                    onMoveDownFromPalisades = {
                        runCatching { appFocusRequesters[4].requestFocus() }
                    },
                    modifier = Modifier.alpha(if (drawerOpen) 0.18f else 1f)
                )
            }

            // Mid Band: Strictly 6 Full Tiles
            MidBandAppRow(
                apps = coreApps,
                focusRequesters = appFocusRequesters,
                onAppClick = { spec ->
                    val launched = AppCatalog.launchCoreApp(context, spec)
                    if (!launched) showToast("${spec.title} is not installed")
                },
                onMoveUpFromTile = { tileIndex ->
                    if (tileIndex <= 2 && nowPlaying != null) {
                        runCatching { spotifyPlayPauseFocusRequester.requestFocus() }
                    } else {
                        runCatching { palisadesFocusRequester.requestFocus() }
                    }
                }
            )
        }

        // Whisper Top Utility Handle & Hidden Utility Drawer
        WhisperTopHandle(
            visible = !drawerOpen && !anyModalOpen,
            onClick = { drawerOpen = true },
            modifier = Modifier.align(Alignment.TopCenter)
        )

        UtilityDrawer(
            open = drawerOpen && !anyModalOpen,
            firstItemFocusRequester = drawerFocusRequester,
            onAction = { action ->
                when (action) {
                    UtilityAction.ALL_APPS -> {
                        drawerOpen = false
                        installedApps = AppCatalog.loadAllInstalledApps(context)
                        allAppsOpen = true
                    }
                    UtilityAction.HDMI_1 -> {
                        drawerOpen = false
                        if (!TvInputHelper.switchHdmi(context, 1)) showToast("HDMI 1 unavailable")
                    }
                    UtilityAction.HDMI_2 -> {
                        drawerOpen = false
                        if (!TvInputHelper.switchHdmi(context, 2)) showToast("HDMI 2 unavailable")
                    }
                    UtilityAction.BLUETOOTH -> {
                        drawerOpen = false
                        TvInputHelper.openBluetoothSettings(context)
                    }
                    UtilityAction.TV_SETTINGS -> {
                        drawerOpen = false
                        TvInputHelper.openTvSettings(context)
                    }
                }
            },
            onClose = {
                drawerOpen = false
                runCatching { sfWeatherFocusRequester.requestFocus() }
            },
            modifier = Modifier.align(Alignment.TopCenter)
        )

        if (sfModalOpen) {
            SfWeatherModal(
                sf = sfWeather,
                onDismiss = {
                    sfModalOpen = false
                    runCatching { sfWeatherFocusRequester.requestFocus() }
                }
            )
        }

        if (snowModalOpen) {
            PalisadesSnowModal(
                palisades = palisades,
                onDismiss = {
                    snowModalOpen = false
                    runCatching { palisadesFocusRequester.requestFocus() }
                }
            )
        }

        if (allAppsOpen) {
            AllAppsModal(
                apps = installedApps,
                onSelectApp = { app ->
                    allAppsOpen = false
                    if (!AppCatalog.launchPackage(context, app.packageName)) {
                        showToast("Unable to open ${app.label}")
                    }
                },
                onDismiss = {
                    allAppsOpen = false
                    runCatching { appFocusRequesters[0].requestFocus() }
                }
            )
        }

        AnimatedVisibility(
            visible = toastMessage != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 20.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color(0xD112161E))
                    .border(1.dp, Color(0x29FFFFFF), CircleShape)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = toastMessage.orEmpty(),
                    fontSize = 7.75.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xF5FFFFFF)
                )
            }
        }
    }
}
