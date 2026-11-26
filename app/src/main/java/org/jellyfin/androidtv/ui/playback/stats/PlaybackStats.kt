package org.jellyfin.androidtv.ui.playback.stats

import org.jellyfin.sdk.model.api.PlayMethod

/**
 * Raw values read from the player (ExoPlayer) at a single point in time.
 * Every field is nullable; "unset" sentinels (such as `Format.NO_VALUE`) must already be converted to null.
 */
data class PlayerSnapshot(
	val videoWidth: Int? = null,
	val videoHeight: Int? = null,
	val videoBitrate: Int? = null,
	val videoFrameRate: Float? = null,
	val videoMimeType: String? = null,
	val audioMimeType: String? = null,
	val audioChannelCount: Int? = null,
	val audioSampleRate: Int? = null,
	val audioBitrate: Int? = null,
	val bufferedAheadMs: Long? = null,
	val droppedFrames: Int? = null,
	val bandwidthBps: Long? = null,
)

/** Interpreted playback information, still unformatted. Null means "unavailable". */
data class PlaybackStats(
	val playback: PlaybackSection,
	val video: VideoSection,
	val audio: AudioSection,
	val performance: PerformanceSection,
)

data class PlaybackSection(
	val method: PlayMethod?,
	/** Raw reason tokens as reported by the server, e.g. `ContainerNotSupported`. */
	val transcodeReasons: List<String>,
	val container: String?,
)

data class VideoSection(
	val sourceWidth: Int?,
	val sourceHeight: Int?,
	val displayWidth: Int?,
	val displayHeight: Int?,
	val codec: String?,
	val frameRate: Float?,
	val currentBitrate: Int?,
	val sourceBitrate: Int?,
	val rangeType: String?,
)

data class AudioSection(
	val codec: String?,
	val channels: Int?,
	val channelLayout: String?,
	val sampleRate: Int?,
	val bitrate: Int?,
	val language: String?,
)

data class PerformanceSection(
	val bufferedAheadMs: Long?,
	val droppedFrames: Int?,
	val positionMs: Long?,
	val durationMs: Long?,
	val bandwidthBps: Long?,
)
