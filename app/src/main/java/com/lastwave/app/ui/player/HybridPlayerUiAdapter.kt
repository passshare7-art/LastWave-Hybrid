package com.lastwave.app.ui.player

import androidx.compose.runtime.Immutable
import com.lastwave.app.playback.MusicPlayer
import com.lastwave.app.playback.PlayableTrack
import com.lastwave.app.playback.PlaybackChromeState
import com.lastwave.app.playback.PlaybackProgressState

/**
 * UI-only presentation model for BitChord-inspired player components.
 *
 * The adapter deliberately accepts LastWave playback models and delegates
 * transport actions to LastWave's MusicPlayer. It contains no player,
 * repository, session, stream-resolution, or audio-routing implementation.
 */
@Immutable
data class HybridTrackUi(
    val title: String,
    val artist: String,
    val album: String?,
    val artworkUrl: String?,
    val durationMs: Long?,
)

@Immutable
data class HybridPlayerUiState(
    val currentTrack: HybridTrackUi?,
    val isPlaying: Boolean,
    val isBuffering: Boolean,
    val queueSize: Int,
    val shuffleEnabled: Boolean,
    val positionMs: Long,
    val durationMs: Long,
)

@Immutable
data class HybridPlayerUiActions(
    val onPrevious: () -> Unit,
    val onPlayPause: () -> Unit,
    val onNext: () -> Unit,
    val onSeekTo: (Long) -> Unit,
)

/** Maps LastWave's stable chrome + progress streams into a UI-friendly state. */
fun hybridPlayerUiState(
    chrome: PlaybackChromeState,
    progress: PlaybackProgressState,
): HybridPlayerUiState = HybridPlayerUiState(
    currentTrack = chrome.current?.toHybridTrackUi(),
    isPlaying = chrome.isPlaying,
    isBuffering = chrome.isBuffering,
    queueSize = chrome.queueSize,
    shuffleEnabled = chrome.shuffleEnabled,
    positionMs = progress.positionMs,
    durationMs = progress.durationMs,
)

/** Keeps the UI model independent of LastWave's queue and playback internals. */
fun PlayableTrack.toHybridTrackUi(): HybridTrackUi = HybridTrackUi(
    title = title,
    artist = artist,
    album = album,
    artworkUrl = artworkUrl,
    durationMs = durationMs,
)

/** Transport remains delegated to the existing LastWave player instance. */
fun MusicPlayer.toHybridPlayerUiActions(): HybridPlayerUiActions = HybridPlayerUiActions(
    onPrevious = this::previous,
    onPlayPause = this::togglePlayPause,
    onNext = this::next,
    onSeekTo = this::seekTo,
)
