package org.jellyfin.androidtv.ui.playback.stats

import androidx.annotation.StringRes
import org.jellyfin.androidtv.R
import java.net.URLDecoder

/**
 * Extracts and describes the transcode reasons that Jellyfin servers put into the
 * `TranscodeReasons` query parameter of transcoding URLs.
 */
object TranscodeReasons {
	private const val PARAMETER = "TranscodeReasons"

	// PUBLIC_INTERFACE
	/** Returns the distinct reason tokens found in [mediaUrl], or an empty list when none are present. */
	fun parse(mediaUrl: String?): List<String> {
		if (mediaUrl.isNullOrBlank()) return emptyList()
		val query = mediaUrl.substringAfter('?', "").substringBefore('#')
		if (query.isEmpty()) return emptyList()

		return query.split('&')
			.mapNotNull { pair ->
				val key = pair.substringBefore('=')
				if (key.equals(PARAMETER, ignoreCase = true) && pair.contains('=')) pair.substringAfter('=') else null
			}
			.flatMap { value ->
				val decoded = runCatching { URLDecoder.decode(value, "UTF-8") }.getOrDefault(value)
				decoded.split(',')
			}
			.map { it.trim() }
			.filter { it.isNotEmpty() }
			.distinct()
	}

	// PUBLIC_INTERFACE
	/** Maps a server reason token to a grouped, plain-language string resource. */
	@StringRes
	fun labelFor(token: String): Int = when (token) {
		"ContainerNotSupported" -> R.string.playback_stats_reason_container
		"VideoCodecNotSupported",
		"VideoCodecTagNotSupported" -> R.string.playback_stats_reason_video_codec
		"AudioCodecNotSupported",
		"SecondaryAudioNotSupported",
		"AudioIsExternal" -> R.string.playback_stats_reason_audio_codec
		"SubtitleCodecNotSupported" -> R.string.playback_stats_reason_subtitles
		"VideoProfileNotSupported",
		"VideoLevelNotSupported",
		"VideoBitDepthNotSupported",
		"VideoFramerateNotSupported",
		"VideoRangeTypeNotSupported",
		"RefFramesNotSupported",
		"AnamorphicVideoNotSupported",
		"InterlacedVideoNotSupported" -> R.string.playback_stats_reason_video_format
		"VideoResolutionNotSupported" -> R.string.playback_stats_reason_video_resolution
		"AudioChannelsNotSupported",
		"AudioProfileNotSupported",
		"AudioSampleRateNotSupported",
		"AudioBitDepthNotSupported" -> R.string.playback_stats_reason_audio_format
		"ContainerBitrateExceedsLimit",
		"VideoBitrateNotSupported",
		"AudioBitrateNotSupported" -> R.string.playback_stats_reason_bitrate
		"UnknownVideoStreamInfo",
		"UnknownAudioStreamInfo" -> R.string.playback_stats_reason_unknown_info
		"DirectPlayError" -> R.string.playback_stats_reason_direct_play_error
		else -> R.string.playback_stats_reason_other
	}
}
