package com.livingroom.tvlauncher.data

import android.content.ComponentName
import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.os.SystemClock
import androidx.compose.ui.graphics.Color
import androidx.palette.graphics.Palette
import com.livingroom.tvlauncher.service.MediaNotificationListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class NowPlayingState(
    val title: String,
    val subtitle: String,
    val artwork: Bitmap?,
    val ambientStart: Color,
    val ambientEnd: Color,
    val accentBorder: Color,
    val positionMs: Long,
    val durationMs: Long,
    val isPlaying: Boolean = true,
    val packageName: String = "com.spotify.tv.android"
)

class MediaPlaybackObserver(private val context: Context) {

    private val _nowPlaying = MutableStateFlow<NowPlayingState?>(null)
    val nowPlaying: StateFlow<NowPlayingState?> = _nowPlaying.asStateFlow()

    private val listenerComponent = ComponentName(context, MediaNotificationListener::class.java)
    private var activeController: MediaController? = null
    private var manager: MediaSessionManager? = null
    private var pausedSinceElapsedMs: Long? = null

    private val sessionsListener = MediaSessionManager.OnActiveSessionsChangedListener { controllers ->
        bindController(selectPreferredController(controllers.orEmpty()))
    }

    private val controllerCallback = object : MediaController.Callback() {
        override fun onPlaybackStateChanged(state: PlaybackState?) {
            emitCurrent()
        }

        override fun onMetadataChanged(metadata: MediaMetadata?) {
            emitCurrent()
        }

        override fun onSessionDestroyed() {
            refreshSessions()
        }
    }

    fun start() {
        val msm = context.getSystemService(Context.MEDIA_SESSION_SERVICE) as? MediaSessionManager ?: return
        manager = msm
        runCatching {
            msm.addOnActiveSessionsChangedListener(sessionsListener, listenerComponent)
            refreshSessions()
        }.onFailure {
            // Permission not granted yet: keep Spotify card cleanly hidden until allowed
            _nowPlaying.value = null
        }
    }

    fun stop() {
        runCatching {
            activeController?.unregisterCallback(controllerCallback)
            manager?.removeOnActiveSessionsChangedListener(sessionsListener)
        }
        activeController = null
    }

    fun refreshSessions() {
        val msm = manager ?: return
        runCatching {
            val list = msm.getActiveSessions(listenerComponent)
            bindController(selectPreferredController(list))
        }
    }

    fun togglePlayPause() {
        val controller = activeController ?: return
        val state = controller.playbackState?.state
        runCatching {
            if (state == PlaybackState.STATE_PLAYING || state == PlaybackState.STATE_BUFFERING) {
                controller.transportControls.pause()
            } else {
                controller.transportControls.play()
            }
        }
    }

    fun skipToPrevious() {
        runCatching { activeController?.transportControls?.skipToPrevious() }
    }

    fun skipToNext() {
        runCatching { activeController?.transportControls?.skipToNext() }
    }

    fun activePackageName(): String? = activeController?.packageName

    fun tickPosition() {
        val controller = activeController ?: return
        val pb = controller.playbackState ?: return
        val state = pb.state
        val current = _nowPlaying.value ?: return

        if (state == PlaybackState.STATE_PAUSED) {
            val pausedSince = pausedSinceElapsedMs ?: SystemClock.elapsedRealtime().also {
                pausedSinceElapsedMs = it
            }
            if (SystemClock.elapsedRealtime() - pausedSince >= PAUSED_IDLE_HIDE_MS) {
                _nowPlaying.value = null
            } else if (current.isPlaying) {
                _nowPlaying.value = current.copy(isPlaying = false)
            }
            return
        }

        if (state != PlaybackState.STATE_PLAYING && state != PlaybackState.STATE_BUFFERING) {
            if (_nowPlaying.value != null) _nowPlaying.value = null
            return
        }

        pausedSinceElapsedMs = null
        val computedPos = computeRealtimePositionMs(pb)
        _nowPlaying.value = current.copy(
            positionMs = computedPos.coerceIn(0L, maxOf(1L, current.durationMs)),
            isPlaying = true
        )
    }

    private fun selectPreferredController(controllers: List<MediaController>): MediaController? {
        val visible = controllers.filter { ctrl ->
            val st = ctrl.playbackState?.state
            st == PlaybackState.STATE_PLAYING ||
                st == PlaybackState.STATE_BUFFERING ||
                st == PlaybackState.STATE_PAUSED
        }
        val playing = visible.filter {
            val st = it.playbackState?.state
            st == PlaybackState.STATE_PLAYING || st == PlaybackState.STATE_BUFFERING
        }
        return playing.firstOrNull { isSpotifyPackage(it.packageName) }
            ?: playing.firstOrNull()
            ?: visible.firstOrNull { isSpotifyPackage(it.packageName) }
            ?: visible.firstOrNull()
    }

    private fun isSpotifyPackage(pkg: String?): Boolean {
        return pkg == "com.spotify.tv.android" || pkg == "com.spotify.music"
    }

    private fun bindController(next: MediaController?) {
        if (activeController?.sessionToken == next?.sessionToken) {
            emitCurrent()
            return
        }
        activeController?.unregisterCallback(controllerCallback)
        activeController = next
        next?.registerCallback(controllerCallback)
        emitCurrent()
    }

    private fun emitCurrent() {
        val controller = activeController
        val pb = controller?.playbackState
        val state = pb?.state
        val isActive = state == PlaybackState.STATE_PLAYING || state == PlaybackState.STATE_BUFFERING
        val isPaused = state == PlaybackState.STATE_PAUSED

        if (controller == null || pb == null || (!isActive && !isPaused)) {
            pausedSinceElapsedMs = null
            _nowPlaying.value = null
            return
        }

        if (isPaused) {
            val pausedSince = pausedSinceElapsedMs ?: SystemClock.elapsedRealtime().also {
                pausedSinceElapsedMs = it
            }
            if (SystemClock.elapsedRealtime() - pausedSince >= PAUSED_IDLE_HIDE_MS) {
                _nowPlaying.value = null
                return
            }
        } else {
            pausedSinceElapsedMs = null
        }

        val meta = controller.metadata
        val title = meta?.getString(MediaMetadata.METADATA_KEY_TITLE)?.trim().orEmpty()
        if (title.isEmpty()) {
            _nowPlaying.value = null
            return
        }
        val artist = meta?.getString(MediaMetadata.METADATA_KEY_ARTIST)?.trim().orEmpty()
        val album = meta?.getString(MediaMetadata.METADATA_KEY_ALBUM)?.trim().orEmpty()
        val subtitle = listOf(artist, album).filter { it.isNotEmpty() }.joinToString(" · ")
        val art = meta?.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART)
            ?: meta?.getBitmap(MediaMetadata.METADATA_KEY_ART)
        val durationMs = meta?.getLong(MediaMetadata.METADATA_KEY_DURATION)?.coerceAtLeast(1L) ?: 1L
        val posMs = if (isActive) {
            computeRealtimePositionMs(pb).coerceIn(0L, durationMs)
        } else {
            pb.position.coerceIn(0L, durationMs)
        }

        val (startCol, endCol, borderCol) = extractAmbientTint(art)

        _nowPlaying.value = NowPlayingState(
            title = title,
            subtitle = subtitle,
            artwork = art,
            ambientStart = startCol,
            ambientEnd = endCol,
            accentBorder = borderCol,
            positionMs = posMs,
            durationMs = durationMs,
            isPlaying = isActive,
            packageName = controller.packageName ?: "com.spotify.tv.android"
        )
    }

    private fun computeRealtimePositionMs(pb: PlaybackState): Long {
        val delta = SystemClock.elapsedRealtime() - pb.lastPositionUpdateTime
        return pb.position + (delta * pb.playbackSpeed).toLong()
    }

    private fun extractAmbientTint(bitmap: Bitmap?): Triple<Color, Color, Color> {
        if (bitmap == null) {
            return Triple(
                Color(0x8F2E2318),
                Color(0x80101A18),
                Color(0x42E0A25C)
            )
        }
        val palette = Palette.from(bitmap).maximumColorCount(12).generate()
        val dominantInt = palette.getDarkVibrantColor(
            palette.getDarkMutedColor(
                palette.getMutedColor(0xFF2E2318.toInt())
            )
        )
        val warmInt = palette.getVibrantColor(
            palette.getLightMutedColor(0xFFE0A25C.toInt())
        )
        val dom = Color(dominantInt)
        val accent = Color(warmInt)
        return Triple(
            dom.copy(alpha = 0.62f),
            Color(0xFF0E1618).copy(alpha = 0.64f),
            accent.copy(alpha = 0.34f)
        )
    }

    private companion object {
        const val PAUSED_IDLE_HIDE_MS = 180_000L
    }
}
