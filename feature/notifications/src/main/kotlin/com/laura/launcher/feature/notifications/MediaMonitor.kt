package com.laura.launcher.feature.notifications

import android.content.ComponentName
import android.content.Context
import android.graphics.Bitmap
import android.media.AudioManager
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.os.SystemClock
import android.view.KeyEvent
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

data class ActiveMediaState(
    val title: String,
    val artist: String,
    val packageName: String,
    val isPlaying: Boolean,
    val artwork: Bitmap? = null,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
) {
    val progressFraction: Float
        get() = if (durationMs > 0L) (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) else 0f
}

@Singleton
class MediaMonitor @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val manager = context.getSystemService(Context.MEDIA_SESSION_SERVICE) as MediaSessionManager
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val listenerComponent = ComponentName(context, NiagaraNotificationListener::class.java)

    private val _media = MutableStateFlow<ActiveMediaState?>(null)
    val media: StateFlow<ActiveMediaState?> = _media.asStateFlow()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var activeController: MediaController? = null
    private var sessionsListenerRegistered = false
    @Volatile
    private var lastArtworkKey: String? = null
    @Volatile
    private var cachedArtwork: Bitmap? = null

    private val sessionsListener = MediaSessionManager.OnActiveSessionsChangedListener {
        refresh()
    }

    private val controllerCallback = object : MediaController.Callback() {
        override fun onPlaybackStateChanged(state: PlaybackState?) {
            refresh()
        }

        override fun onMetadataChanged(metadata: MediaMetadata?) {
            refresh()
        }

        override fun onSessionDestroyed() {
            refresh()
        }
    }

    init {
        ensureSessionsListenerRegistered()
    }

    private fun ensureSessionsListenerRegistered() {
        if (sessionsListenerRegistered) return
        runCatching {
            manager.addOnActiveSessionsChangedListener(sessionsListener, listenerComponent)
            sessionsListenerRegistered = true
        }
    }

    fun refresh() {
        ensureSessionsListenerRegistered()
        val controllers = runCatching { manager.getActiveSessions(listenerComponent) }.getOrNull().orEmpty()
        val chosen = controllers.firstOrNull {
            it.playbackState?.state == PlaybackState.STATE_PLAYING
        } ?: controllers.firstOrNull()

        if (activeController?.sessionToken != chosen?.sessionToken) {
            runCatching { activeController?.unregisterCallback(controllerCallback) }
            activeController = chosen
            if (chosen != null) {
                runCatching { chosen.registerCallback(controllerCallback) }
            }
        }
        if (chosen == null) {
            lastArtworkKey = null
            cachedArtwork = null
            _media.value = null
            return
        }
        val meta = chosen.metadata
        val title = meta?.getString(MediaMetadata.METADATA_KEY_TITLE).orEmpty()
        if (title.isBlank()) {
            lastArtworkKey = null
            cachedArtwork = null
            _media.value = null
            return
        }
        val artist = meta?.getString(MediaMetadata.METADATA_KEY_ARTIST).orEmpty()
        val playbackState = chosen.playbackState
        val isPlaying = playbackState?.state == PlaybackState.STATE_PLAYING
        val durationMs = meta?.getLong(MediaMetadata.METADATA_KEY_DURATION)?.coerceAtLeast(0L) ?: 0L
        val basePos = playbackState?.position?.coerceAtLeast(0L) ?: 0L
        val positionMs = if (isPlaying && playbackState != null && playbackState.lastPositionUpdateTime > 0L) {
            val elapsed = (SystemClock.elapsedRealtime() - playbackState.lastPositionUpdateTime).coerceAtLeast(0L)
            (basePos + (elapsed * playbackState.playbackSpeed).toLong()).coerceIn(0L, durationMs.takeIf { it > 0L } ?: Long.MAX_VALUE)
        } else {
            basePos
        }
        val rawArt = meta?.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART)
            ?: meta?.getBitmap(MediaMetadata.METADATA_KEY_ART)
        val artKey = "$title|$artist|${chosen.packageName}|${rawArt?.generationId}"
        val artwork: Bitmap? = when {
            rawArt == null -> {
                lastArtworkKey = artKey
                cachedArtwork = null
                null
            }
            artKey == lastArtworkKey -> cachedArtwork
            rawArt.width <= 192 && rawArt.height <= 192 -> {
                lastArtworkKey = artKey
                cachedArtwork = rawArt
                rawArt
            }
            else -> {
                lastArtworkKey = artKey
                cachedArtwork = null
                val targetTitle = title
                val targetArtist = artist
                val targetPkg = chosen.packageName
                scope.launch {
                    val scaled = runCatching {
                        Bitmap.createScaledBitmap(rawArt, 192, 192, true)
                    }.getOrNull() ?: rawArt
                    if (lastArtworkKey == artKey) {
                        cachedArtwork = scaled
                        val current = _media.value
                        if (current != null &&
                            current.title == targetTitle &&
                            current.artist == targetArtist &&
                            current.packageName == targetPkg
                        ) {
                            _media.value = current.copy(artwork = scaled)
                        }
                    }
                }
                null
            }
        }
        _media.value = ActiveMediaState(
            title = title,
            artist = artist,
            packageName = chosen.packageName,
            isPlaying = isPlaying,
            artwork = artwork,
            positionMs = positionMs,
            durationMs = durationMs,
        )
    }

    fun togglePlayPause() {
        val ctrl = activeController
        if (ctrl == null) {
            sendMediaKey(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
            refresh()
            return
        }
        if (ctrl.playbackState?.state == PlaybackState.STATE_PLAYING) {
            ctrl.transportControls.pause()
        } else {
            ctrl.transportControls.play()
        }
        refresh()
    }

    fun skipNext() {
        val ctrl = activeController
        if (ctrl == null) {
            sendMediaKey(KeyEvent.KEYCODE_MEDIA_NEXT)
        } else {
            ctrl.transportControls.skipToNext()
        }
        refresh()
    }

    fun skipPrevious() {
        val ctrl = activeController
        if (ctrl == null) {
            sendMediaKey(KeyEvent.KEYCODE_MEDIA_PREVIOUS)
        } else {
            ctrl.transportControls.skipToPrevious()
        }
        refresh()
    }

    private fun sendMediaKey(keyCode: Int) {
        val now = SystemClock.uptimeMillis()
        runCatching {
            audioManager.dispatchMediaKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_DOWN, keyCode, 0))
            audioManager.dispatchMediaKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_UP, keyCode, 0))
        }
    }
}
