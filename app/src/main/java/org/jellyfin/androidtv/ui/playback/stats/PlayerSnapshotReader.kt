package org.jellyfin.androidtv.ui.playback.stats

import android.content.Context
import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.Format
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.upstream.DefaultBandwidthMeter
import org.jellyfin.androidtv.ui.playback.PlaybackController

/**
 * Reads live playback state from [PlaybackController] and its ExoPlayer on demand.
 * This is the only class of the stats feature that touches the player. Must be called on the main thread.
 *
 * Note: `VideoManager` does not install a custom bandwidth meter, so the default singleton is the
 * one ExoPlayer feeds.
 */
@OptIn(UnstableApi::class)
class PlayerSnapshotReader(
	context: Context,
	private val playbackController: PlaybackController,
) {
	private val appContext = context.applicationContext

	// PUBLIC_INTERFACE
	/** Returns the current interpreted stats, or null when no player or stream is available yet. */
	fun read(): PlaybackStats? {
		val streamInfo = playbackController.currentStreamInfo ?: return null
		val player = playbackController.videoManager?.takeIf { playbackController.hasInitializedVideoManager() }?.mExoPlayer

		return PlaybackStatsInterpreter.interpret(
			playMethod = streamInfo.playMethod,
			mediaUrl = streamInfo.mediaUrl,
			container = streamInfo.container,
			mediaSource = playbackController.currentMediaSource,
			audioStreamIndex = playbackController.audioStreamIndex.takeIf { it >= 0 },
			snapshot = player?.let(::readPlayer),
			positionMs = playbackController.currentPosition,
			durationMs = playbackController.duration,
		)
	}

	private fun readPlayer(player: ExoPlayer): PlayerSnapshot {
		val tracks = player.currentTracks
		val video = selectedFormat(tracks, C.TRACK_TYPE_VIDEO)
		val audio = selectedFormat(tracks, C.TRACK_TYPE_AUDIO)

		return PlayerSnapshot(
			videoWidth = video?.width?.unset(),
			videoHeight = video?.height?.unset(),
			videoBitrate = video?.bitrateOrNull(),
			videoFrameRate = video?.frameRate?.takeIf { it != Format.NO_VALUE.toFloat() },
			videoMimeType = video?.sampleMimeType,
			audioMimeType = audio?.sampleMimeType,
			audioChannelCount = audio?.channelCount?.unset(),
			audioSampleRate = audio?.sampleRate?.unset(),
			audioBitrate = audio?.bitrateOrNull(),
			bufferedAheadMs = player.totalBufferedDuration,
			droppedFrames = player.videoDecoderCounters?.let {
				it.ensureUpdated()
				it.droppedBufferCount
			},
			bandwidthBps = DefaultBandwidthMeter.getSingletonInstance(appContext).bitrateEstimate,
		)
	}

	private fun selectedFormat(tracks: androidx.media3.common.Tracks, type: Int): Format? {
		for (group in tracks.groups) {
			if (group.type != type) continue
			for (i in 0 until group.length) {
				if (group.isTrackSelected(i)) return group.getTrackFormat(i)
			}
		}
		return null
	}

	private fun Int.unset(): Int? = takeIf { it != Format.NO_VALUE }

	private fun Format.bitrateOrNull(): Int? = (averageBitrate.unset() ?: bitrate.unset())
}
