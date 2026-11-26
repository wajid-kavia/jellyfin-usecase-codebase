package org.jellyfin.androidtv.ui.playback.stats

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe
import org.jellyfin.androidtv.R

class TranscodeReasonsTests : FunSpec({
	test("parse returns every comma-separated reason") {
		val url = "http://server/videos/1/master.m3u8?VideoCodec=h264&TranscodeReasons=ContainerNotSupported,AudioCodecNotSupported&x=1"

		TranscodeReasons.parse(url) shouldBe listOf("ContainerNotSupported", "AudioCodecNotSupported")
	}

	test("parse decodes URL-encoded separators") {
		val url = "http://server/stream?TranscodeReasons=VideoCodecNotSupported%2CAudioCodecNotSupported"

		TranscodeReasons.parse(url) shouldBe listOf("VideoCodecNotSupported", "AudioCodecNotSupported")
	}

	test("parse is case-insensitive for the parameter name and removes duplicates") {
		val url = "http://server/stream?transcodereasons=ContainerNotSupported,ContainerNotSupported#frag"

		TranscodeReasons.parse(url) shouldBe listOf("ContainerNotSupported")
	}

	test("parse returns empty list when the parameter is absent") {
		TranscodeReasons.parse("http://server/stream?VideoCodec=h264").shouldBeEmpty()
		TranscodeReasons.parse("http://server/stream").shouldBeEmpty()
	}

	test("parse returns empty list for null, blank or valueless input") {
		TranscodeReasons.parse(null).shouldBeEmpty()
		TranscodeReasons.parse("  ").shouldBeEmpty()
		TranscodeReasons.parse("http://server/stream?TranscodeReasons").shouldBeEmpty()
		TranscodeReasons.parse("http://server/stream?TranscodeReasons=").shouldBeEmpty()
	}

	test("labelFor maps known tokens to grouped labels") {
		TranscodeReasons.labelFor("ContainerNotSupported") shouldBe R.string.playback_stats_reason_container
		TranscodeReasons.labelFor("VideoCodecNotSupported") shouldBe R.string.playback_stats_reason_video_codec
		TranscodeReasons.labelFor("AudioCodecNotSupported") shouldBe R.string.playback_stats_reason_audio_codec
		TranscodeReasons.labelFor("SubtitleCodecNotSupported") shouldBe R.string.playback_stats_reason_subtitles
		TranscodeReasons.labelFor("VideoResolutionNotSupported") shouldBe R.string.playback_stats_reason_video_resolution
		TranscodeReasons.labelFor("ContainerBitrateExceedsLimit") shouldBe R.string.playback_stats_reason_bitrate
		TranscodeReasons.labelFor("AudioChannelsNotSupported") shouldBe R.string.playback_stats_reason_audio_format
		TranscodeReasons.labelFor("VideoProfileNotSupported") shouldBe R.string.playback_stats_reason_video_format
		TranscodeReasons.labelFor("DirectPlayError") shouldBe R.string.playback_stats_reason_direct_play_error
	}

	test("labelFor maps unknown tokens to the generic label") {
		TranscodeReasons.labelFor("SomethingNew") shouldBe R.string.playback_stats_reason_other
	}
})
