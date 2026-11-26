package org.jellyfin.androidtv.ui.playback.stats

import org.jellyfin.androidtv.R
import org.jellyfin.sdk.model.api.PlayMethod

/** A single labelled value in the stats panel. */
data class StatsRow(val label: String, val value: String)

/** A titled group of rows in the stats panel. */
data class StatsSection(val title: String, val rows: List<StatsRow>)

/** Display-ready content of the stats panel. */
data class PlaybackStatsUiModel(val sections: List<StatsSection>)

/**
 * Turns [PlaybackStats] into display-ready text. All text comes from [StatsTextProvider];
 * unavailable values are rendered as the "unavailable" string (a dash), never as "null".
 */
class PlaybackStatsFormatter(private val text: StatsTextProvider) {
	private val unavailable get() = text.get(R.string.playback_stats_unavailable)

	// PUBLIC_INTERFACE
	/** Formats [stats]; a null input yields a model in which every value is a dash. */
	fun format(stats: PlaybackStats?): PlaybackStatsUiModel {
		val playback = stats?.playback
		val video = stats?.video
		val audio = stats?.audio
		val perf = stats?.performance

		val playbackRows = buildList {
			add(row(R.string.playback_stats_label_method, methodText(playback?.method)))
			if (playback?.method == PlayMethod.TRANSCODE) {
				add(row(R.string.playback_stats_label_reason, reasonText(playback.transcodeReasons)))
			}
			add(row(R.string.playback_stats_label_container, playback?.container))
		}

		val videoRows = listOf(
			row(R.string.playback_stats_label_resolution, resolutionText(video)),
			row(R.string.playback_stats_label_codec, video?.codec),
			row(R.string.playback_stats_label_frame_rate, frameRateText(video?.frameRate)),
			row(R.string.playback_stats_label_bitrate, bitrateText(video?.currentBitrate?.toLong())),
			row(R.string.playback_stats_label_source_bitrate, bitrateText(video?.sourceBitrate?.toLong())),
			row(R.string.playback_stats_label_dynamic_range, video?.rangeType),
		)

		val audioRows = listOf(
			row(R.string.playback_stats_label_codec, audio?.codec),
			row(R.string.playback_stats_label_channels, channelsText(audio)),
			row(R.string.playback_stats_label_sample_rate, sampleRateText(audio?.sampleRate)),
			row(R.string.playback_stats_label_bitrate, bitrateText(audio?.bitrate?.toLong())),
			row(R.string.playback_stats_label_language, audio?.language),
		)

		val performanceRows = listOf(
			row(R.string.playback_stats_label_buffered, perf?.bufferedAheadMs?.let { text.get(R.string.playback_stats_seconds, it / 1000) }),
			row(R.string.playback_stats_label_dropped_frames, perf?.droppedFrames?.toString()),
			row(R.string.playback_stats_label_position, positionText(perf)),
			row(R.string.playback_stats_label_bandwidth, bitrateText(perf?.bandwidthBps)),
		)

		return PlaybackStatsUiModel(
			listOf(
				StatsSection(text.get(R.string.playback_stats_section_playback), playbackRows),
				StatsSection(text.get(R.string.playback_stats_section_video), videoRows),
				StatsSection(text.get(R.string.playback_stats_section_audio), audioRows),
				StatsSection(text.get(R.string.playback_stats_section_performance), performanceRows),
			)
		)
	}

	private fun row(labelRes: Int, value: String?) = StatsRow(text.get(labelRes), value ?: unavailable)

	private fun methodText(method: PlayMethod?): String? = when (method) {
		PlayMethod.DIRECT_PLAY -> text.get(R.string.playback_stats_method_direct_play)
		PlayMethod.DIRECT_STREAM -> text.get(R.string.playback_stats_method_direct_stream)
		PlayMethod.TRANSCODE -> text.get(R.string.playback_stats_method_transcode)
		null -> null
	}

	private fun reasonText(tokens: List<String>): String? {
		val labels = tokens.map { TranscodeReasons.labelFor(it) }.distinct().map { text.get(it) }
		return labels.takeIf { it.isNotEmpty() }?.joinToString(", ")
	}

	private fun resolutionText(video: VideoSection?): String? {
		if (video == null) return null
		val source = pair(video.sourceWidth, video.sourceHeight)
		val display = pair(video.displayWidth, video.displayHeight)
		return when {
			source != null && display != null && source != display -> text.get(
				R.string.playback_stats_resolution_scaled,
				source.first, source.second, display.first, display.second
			)
			display != null -> text.get(R.string.playback_stats_resolution, display.first, display.second)
			source != null -> text.get(R.string.playback_stats_resolution, source.first, source.second)
			else -> null
		}
	}

	private fun pair(width: Int?, height: Int?): Pair<Int, Int>? =
		if (width != null && height != null) width to height else null

	private fun frameRateText(rate: Float?): String? {
		if (rate == null) return null
		val rounded = Math.round(rate)
		return if (kotlin.math.abs(rate - rounded) < 0.005f) text.get(R.string.playback_stats_fps_whole, rounded)
		else text.get(R.string.playback_stats_fps, rate.toDouble())
	}

	private fun bitrateText(bps: Long?): String? = when {
		bps == null -> null
		bps >= 1_000_000L -> text.get(R.string.playback_stats_mbps, bps / 1_000_000.0)
		else -> text.get(R.string.playback_stats_kbps, Math.round(bps / 1000.0))
	}

	private fun sampleRateText(hz: Int?): String? = when {
		hz == null -> null
		hz % 1000 == 0 -> text.get(R.string.playback_stats_khz_whole, hz / 1000)
		else -> text.get(R.string.playback_stats_khz, hz / 1000.0)
	}

	private fun channelsText(audio: AudioSection?): String? =
		audio?.channelLayout ?: audio?.channels?.let { text.get(R.string.playback_stats_channel_count, it) }

	private fun positionText(perf: PerformanceSection?): String? {
		val position = perf?.positionMs ?: return null
		val duration = perf.durationMs?.let(::clock) ?: unavailable
		return text.get(R.string.playback_stats_position_of, clock(position), duration)
	}

	/** Locale-independent `m:ss` / `h:mm:ss`. */
	private fun clock(ms: Long): String {
		val total = ms / 1000
		val h = total / 3600
		val m = (total % 3600) / 60
		val s = total % 60
		val ss = s.toString().padStart(2, '0')
		return if (h > 0) "$h:${m.toString().padStart(2, '0')}:$ss" else "$m:$ss"
	}
}
