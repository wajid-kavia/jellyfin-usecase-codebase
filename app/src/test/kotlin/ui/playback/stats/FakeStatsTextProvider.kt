package org.jellyfin.androidtv.ui.playback.stats

import org.jellyfin.androidtv.R
import java.util.Locale

/**
 * Deterministic English [StatsTextProvider] for unit tests. Patterns mirror `strings.xml`
 * so no Android runtime is required. Unknown ids fail loudly to catch missing mappings.
 */
class FakeStatsTextProvider : StatsTextProvider {
	private val patterns = mapOf(
		R.string.playback_stats_unavailable to "–",
		R.string.playback_stats_section_playback to "Playback",
		R.string.playback_stats_section_video to "Video",
		R.string.playback_stats_section_audio to "Audio",
		R.string.playback_stats_section_performance to "Performance",
		R.string.playback_stats_label_method to "Method",
		R.string.playback_stats_label_reason to "Reason",
		R.string.playback_stats_label_container to "Container",
		R.string.playback_stats_label_resolution to "Resolution",
		R.string.playback_stats_label_codec to "Codec",
		R.string.playback_stats_label_frame_rate to "Frame rate",
		R.string.playback_stats_label_bitrate to "Bitrate",
		R.string.playback_stats_label_source_bitrate to "Source bitrate",
		R.string.playback_stats_label_dynamic_range to "Dynamic range",
		R.string.playback_stats_label_channels to "Channels",
		R.string.playback_stats_label_sample_rate to "Sample rate",
		R.string.playback_stats_label_language to "Language",
		R.string.playback_stats_label_buffered to "Buffered ahead",
		R.string.playback_stats_label_dropped_frames to "Dropped frames",
		R.string.playback_stats_label_position to "Position",
		R.string.playback_stats_label_bandwidth to "Bandwidth",
		R.string.playback_stats_method_direct_play to "Direct play",
		R.string.playback_stats_method_direct_stream to "Direct stream",
		R.string.playback_stats_method_transcode to "Transcode",
		R.string.playback_stats_mbps to "%1\$.1f Mbps",
		R.string.playback_stats_kbps to "%1\$d kbps",
		R.string.playback_stats_resolution to "%1\$dx%2\$d",
		R.string.playback_stats_resolution_scaled to "%1\$dx%2\$d -> %3\$dx%4\$d",
		R.string.playback_stats_fps_whole to "%1\$d fps",
		R.string.playback_stats_fps to "%1\$.2f fps",
		R.string.playback_stats_khz_whole to "%1\$d kHz",
		R.string.playback_stats_khz to "%1\$.1f kHz",
		R.string.playback_stats_channel_count to "%1\$d ch",
		R.string.playback_stats_seconds to "%1\$d s",
		R.string.playback_stats_position_of to "%1\$s / %2\$s",
		R.string.playback_stats_reason_container to "Container format not supported by this device",
		R.string.playback_stats_reason_video_codec to "Video codec not supported by this device",
		R.string.playback_stats_reason_audio_codec to "Audio codec not supported by this device",
		R.string.playback_stats_reason_subtitles to "Subtitle format needs conversion",
		R.string.playback_stats_reason_video_format to "Video profile or format not supported",
		R.string.playback_stats_reason_video_resolution to "Video resolution not supported",
		R.string.playback_stats_reason_audio_format to "Audio format not supported",
		R.string.playback_stats_reason_bitrate to "Bitrate exceeds the streaming limit",
		R.string.playback_stats_reason_unknown_info to "Stream information is incomplete",
		R.string.playback_stats_reason_direct_play_error to "Direct play failed",
		R.string.playback_stats_reason_other to "Other reason",
	)

	override fun get(id: Int, vararg args: Any): String {
		val pattern = patterns[id] ?: error("No fake text registered for resource id $id")
		return if (args.isEmpty()) pattern else String.format(Locale.US, pattern, *args)
	}
}
