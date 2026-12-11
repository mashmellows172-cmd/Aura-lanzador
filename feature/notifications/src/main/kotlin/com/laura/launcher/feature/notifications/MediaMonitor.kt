package com.laura.launcher.feature.notifications

import android.content.ComponentName
import android.content.Context
import android.media.AudioManager
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.os.SystemClock
import android.view.KeyEvent
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

data class ActiveMediaState(
    val title: String,
    val artist: String,
    val packageName: String,
    val isPlaying: Boolean,
)

@Singleton
class MediaMonitor @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val manager = context.getSystemService(Context.MEDIA_SESSION_SERVICE) as MediaSessionManager
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val listenerComponent = ComponentName(context, NiagaraNotificationListener::class.java)

    private val _media = MutableStateFlow<ActiveMediaState?>(null)
    val media: StateFlow<ActiveMediaState?> = _media.asStateFlow()

    private var activeController: MediaController? = null

    fun refresh() {
        val controllers = runCatching { manager.getActiveSessions(listenerComponent) }.getOrNull().orEmpty()
        val chosen = controllers.firstOrNull {
            it.playbackState?.state == PlaybackState.STATE_PLAYING
        } ?: controllers.firstOrNull()

        activeController = chosen
        if (chosen == null) {
            _media.value = null
            return
        }
        val meta = chosen.metadata
        val title = meta?.getString(MediaMetadata.METADATA_KEY_TITLE).orEmpty()
        if (title.isBlank()) {
            _media.value = null
            return
        }
        val artist = meta?.getString(MediaMetadata.METADATA_KEY_ARTIST).orEmpty()
        val isPlaying = chosen.playbackState?.state == PlaybackState.STATE_PLAYING
        _media.value = ActiveMediaState(
            title = title,
            artist = artist,
            packageName = chosen.packageName,
            isPlaying = isPlaying,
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
