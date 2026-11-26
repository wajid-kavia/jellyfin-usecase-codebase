package org.jellyfin.androidtv.ui.playback.stats

import org.jellyfin.sdk.model.api.MediaSourceInfo
import org.jellyfin.sdk.model.api.MediaStream
import org.jellyfin.sdk.model.api.MediaStreamType
import org.jellyfin.sdk.model.api.PlayMethod
import org.jellyfin.sdk.model.api.VideoRangeType

/**
 * Combines server-reported media information with live player values into [PlaybackStats].
 *
 * Precedence: when transcoding, values the player is actually decoding win; for direct play and direct
 * stream the server-reported source values win, with the player's values as fallback.
 * Zero and negative numbers are treated as unavailable.
 */
object PlaybackStatsInterpreter {
	// PUBLIC_INTERFACE
	/** Builds [PlaybackStats] from the given (possibly missing) inputs. Never throws on missing data. */
	@Suppress("LongParameterList")
	fun interpret(
		playMethod: PlayMethod?,
		mediaUrl: String?,
		container: String?,
		mediaSource: MediaSourceInfo?,
		audioStreamIndex: Int?,
		snapshot: PlayerSnapshot?,
		positionMs: Long?,
		durationMs: Long?,
	): PlaybackStats {
		val streams = mediaSource?.mediaStreams.orEmpty()
		val videoStream = streams.firstOrNull { it.type == MediaStreamType.VIDEO }
		val audioStream = streams.firstOrNull { it.type == MediaStreamType.AUDIO && it.index == audioStreamIndex }
			?: if (audioStreamIndex == null) streams.firstOrNull { it.type == MediaStreamType.AUDIO } else null
		val transcoding = playMethod == PlayMethod.TRANSCODE

		return PlaybackStats(
			playback = PlaybackSection(
				method = playMethod,
				transcodeReasons = if (transcoding) TranscodeReasons.parse(mediaUrl) else emptyList(),
				container = container.clean() ?: mediaSource?.container.clean(),
			),
			video = interpretVideo(videoStream, mediaSource, snapshot, transcoding),
			audio = interpretAudio(audioStream, snapshot, transcoding),
			performance = PerformanceSection(
				bufferedAheadMs = snapshot?.bufferedAheadMs.positive(),
				droppedFrames = snapshot?.droppedFrames?.takeIf { it >= 0 },
				positionMs = positionMs?.takeIf { it >= 0 },
				durationMs = durationMs.positive(),
				bandwidthBps = snapshot?.bandwidthBps.positive(),
			),
		)
	}

	private fun interpretVideo(
		stream: MediaStream?,
		mediaSource: MediaSourceInfo?,
		snapshot: PlayerSnapshot?,
		transcoding: Boolean,
	): VideoSection {
		val sourceWidth = stream?.width.positive()
		val sourceHeight = stream?.height.positive()
		val playerWidth = snapshot?.videoWidth.positive()
		val playerHeight = snapshot?.videoHeight.positive()
		val playerSize = playerWidth != null && playerHeight != null
		val sourceSize = sourceWidth != null && sourceHeight != null

		// Displayed size: the decoded size if known, otherwise assume it equals the source size
		val usePlayerSize = playerSize && (transcoding || !sourceSize)
		val displayWidth = if (usePlayerSize) playerWidth else if (sourceSize) sourceWidth else playerWidth
		val displayHeight = if (usePlayerSize) playerHeight else if (sourceSize) sourceHeight else playerHeight

		val sourceCodec = stream?.codec.clean()
		val playerCodec = snapshot?.videoMimeType.codecFromMime()
		val sourceFrameRate = (stream?.realFrameRate ?: stream?.averageFrameRate).positive()
		val playerFrameRate = snapshot?.videoFrameRate.positive()
		val sourceBitrate = stream?.bitRate.positive() ?: mediaSource?.bitrate.positive()
		val playerBitrate = snapshot?.videoBitrate.positive()

		return VideoSection(
			sourceWidth = sourceWidth,
			sourceHeight = sourceHeight,
			displayWidth = displayWidth,
			displayHeight = displayHeight,
			codec = displayCodec(if (transcoding) playerCodec ?: sourceCodec else sourceCodec ?: playerCodec),
			frameRate = if (transcoding) playerFrameRate ?: sourceFrameRate else sourceFrameRate ?: playerFrameRate,
			currentBitrate = if (transcoding) playerBitrate ?: sourceBitrate else sourceBitrate ?: playerBitrate,
			sourceBitrate = sourceBitrate,
			rangeType = stream?.videoRangeType?.takeIf { it != VideoRangeType.UNKNOWN }?.serialName,
		)
	}

	private fun interpretAudio(stream: MediaStream?, snapshot: PlayerSnapshot?, transcoding: Boolean): AudioSection {
		val sourceCodec = stream?.codec.clean()
		val playerCodec = snapshot?.audioMimeType.codecFromMime()
		val sourceChannels = stream?.channels.positive()
		val playerChannels = snapshot?.audioChannelCount.positive()
		val sourceRate = stream?.sampleRate.positive()
		val playerRate = snapshot?.audioSampleRate.positive()
		val sourceBitrate = stream?.bitRate.positive()
		val playerBitrate = snapshot?.audioBitrate.positive()

		return AudioSection(
			codec = displayCodec(if (transcoding) playerCodec ?: sourceCodec else sourceCodec ?: playerCodec),
			channels = if (transcoding) playerChannels ?: sourceChannels else sourceChannels ?: playerChannels,
			// The layout name only describes the source stream
			channelLayout = if (transcoding && playerChannels != null && playerChannels != sourceChannels) null
			else stream?.channelLayout.clean(),
			sampleRate = if (transcoding) playerRate ?: sourceRate else sourceRate ?: playerRate,
			bitrate = if (transcoding) playerBitrate ?: sourceBitrate else sourceBitrate ?: playerBitrate,
			language = stream?.language.clean()?.takeUnless { it.equals("und", ignoreCase = true) },
		)
	}

	private fun String?.clean(): String? = this?.trim()?.takeIf { it.isNotEmpty() }

	private fun Int?.positive(): Int? = this?.takeIf { it > 0 }
	private fun Long?.positive(): Long? = this?.takeIf { it > 0 }
	private fun Float?.positive(): Float? = this?.takeIf { it > 0f }

	/** Converts a MIME type like `video/avc` into a codec name like `h264`. */
	private fun String?.codecFromMime(): String? {
		val subtype = this.clean()?.substringAfter('/')?.lowercase() ?: return null
		return when (subtype) {
			"avc" -> "h264"
			"mp4a-latm" -> "aac"
			"ac-3" -> "ac3"
			"eac3", "e-ac3" -> "eac3"
			"true-hd" -> "truehd"
			"vnd.dts" -> "dts"
			"vnd.dts.hd" -> "dts-hd"
			"x-vnd.on2.vp9" -> "vp9"
			"x-vnd.on2.vp8" -> "vp8"
			"av01" -> "av1"
			else -> subtype
		}
	}

	/** Maps raw codec identifiers to the names users know; unknown codecs are upper-cased. */
	private fun displayCodec(codec: String?): String? = when (val value = codec.clean()?.lowercase()) {
		null -> null
		"h264", "avc" -> "H.264"
		"hevc", "h265" -> "HEVC"
		"eac3" -> "E-AC3"
		"truehd" -> "TrueHD"
		"dts-hd" -> "DTS-HD"
		else -> value.uppercase()
	}
}
