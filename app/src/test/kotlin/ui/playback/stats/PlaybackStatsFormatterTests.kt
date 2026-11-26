package org.jellyfin.androidtv.ui.playback.stats

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotContain
import org.jellyfin.sdk.model.api.PlayMethod

class PlaybackStatsFormatterTests : FunSpec({
	val formatter = PlaybackStatsFormatter(FakeStatsTextProvider())
	val dash = "–"

	fun emptyStats(method: PlayMethod? = null, reasons: List<String> = emptyList()) = PlaybackStats(
		playback = PlaybackSection(method, reasons, container = null),
		video = VideoSection(null, null, null, null, null, null, null, null, null),
		audio = AudioSection(null, null, null, null, null, null),
		performance = PerformanceSection(null, null, null, null, null),
	)

	fun PlaybackStatsUiModel.value(section: String, label: String): String =
		sections.first { it.title == section }.rows.first { it.label == label }.value

	test("formats a complete direct play snapshot") {
		val stats = PlaybackStats(
			playback = PlaybackSection(PlayMethod.DIRECT_PLAY, emptyList(), "mkv"),
			video = VideoSection(1920, 1080, 1920, 1080, "H.264", 23.976f, 8_200_000, 9_000_000, "HDR10"),
			audio = AudioSection("E-AC3", 6, "5.1", 48_000, 640_000, "eng"),
			performance = PerformanceSection(12_500, 3, 3_723_000, 7_200_000, 25_000_000),
		)

		val model = formatter.format(stats)

		model.sections.map { it.title } shouldBe listOf("Playback", "Video", "Audio", "Performance")
		model.value("Playback", "Method") shouldBe "Direct play"
		model.value("Playback", "Container") shouldBe "mkv"
		model.value("Video", "Resolution") shouldBe "1920x1080"
		model.value("Video", "Codec") shouldBe "H.264"
		model.value("Video", "Frame rate") shouldBe "23.98 fps"
		model.value("Video", "Bitrate") shouldBe "8.2 Mbps"
		model.value("Video", "Source bitrate") shouldBe "9.0 Mbps"
		model.value("Video", "Dynamic range") shouldBe "HDR10"
		model.value("Audio", "Channels") shouldBe "5.1"
		model.value("Audio", "Sample rate") shouldBe "48 kHz"
		model.value("Audio", "Bitrate") shouldBe "640 kbps"
		model.value("Audio", "Language") shouldBe "eng"
		model.value("Performance", "Buffered ahead") shouldBe "12 s"
		model.value("Performance", "Dropped frames") shouldBe "3"
		model.value("Performance", "Position") shouldBe "1:02:03 / 2:00:00"
		model.value("Performance", "Bandwidth") shouldBe "25.0 Mbps"
	}

	test("formats bitrates below one megabit as kbps") {
		val stats = emptyStats().copy(audio = AudioSection(null, null, null, null, 640_000, null))

		formatter.format(stats).value("Audio", "Bitrate") shouldBe "640 kbps"
	}

	test("shows source and displayed resolution when they differ") {
		val stats = emptyStats().copy(video = emptyStats().video.copy(
			sourceWidth = 3840, sourceHeight = 2160, displayWidth = 1920, displayHeight = 1080,
		))

		formatter.format(stats).value("Video", "Resolution") shouldBe "3840x2160 -> 1920x1080"
	}

	test("shows a single resolution when only one size is known") {
		val stats = emptyStats().copy(video = emptyStats().video.copy(sourceWidth = 1280, sourceHeight = 720))

		formatter.format(stats).value("Video", "Resolution") shouldBe "1280x720"
	}

	test("formats whole and fractional frame rates") {
		fun fps(rate: Float) = formatter.format(
			emptyStats().copy(video = emptyStats().video.copy(frameRate = rate))
		).value("Video", "Frame rate")

		fps(24f) shouldBe "24 fps"
		fps(23.976f) shouldBe "23.98 fps"
	}

	test("formats positions with and without hours") {
		fun position(positionMs: Long, durationMs: Long?) = formatter.format(
			emptyStats().copy(performance = PerformanceSection(null, null, positionMs, durationMs, null))
		).value("Performance", "Position")

		position(3_723_000, 7_200_000) shouldBe "1:02:03 / 2:00:00"
		position(65_000, 600_000) shouldBe "1:05 / 10:00"
		position(65_000, null) shouldBe "1:05 / $dash"
	}

	test("falls back to the channel count when no layout is known") {
		val stats = emptyStats().copy(audio = AudioSection(null, 2, null, 44_100, null, null))
		val model = formatter.format(stats)

		model.value("Audio", "Channels") shouldBe "2 ch"
		model.value("Audio", "Sample rate") shouldBe "44.1 kHz"
	}

	test("transcode adds a reason row with plain-language text") {
		val stats = emptyStats(
			PlayMethod.TRANSCODE,
			listOf("ContainerBitrateExceedsLimit", "VideoBitrateNotSupported", "AudioCodecNotSupported"),
		)

		val rows = formatter.format(stats).sections.first().rows

		rows.map { it.label } shouldBe listOf("Method", "Reason", "Container")
		formatter.format(stats).value("Playback", "Method") shouldBe "Transcode"
		// Both bitrate tokens collapse into a single label
		formatter.format(stats).value("Playback", "Reason") shouldBe
			"Bitrate exceeds the streaming limit, Audio codec not supported by this device"
	}

	test("transcode without known reasons shows a dash") {
		formatter.format(emptyStats(PlayMethod.TRANSCODE)).value("Playback", "Reason") shouldBe dash
	}

	test("non-transcode playback has no reason row") {
		val rows = formatter.format(emptyStats(PlayMethod.DIRECT_STREAM)).sections.first().rows

		rows.map { it.label } shouldBe listOf("Method", "Container")
		rows.first().value shouldBe "Direct stream"
	}

	test("missing data renders dashes and never the text null") {
		val model = formatter.format(emptyStats())

		model.sections shouldHaveSize 4
		model.sections.flatMap { it.rows }.forEach { row ->
			row.value shouldBe dash
			row.value shouldNotContain "null"
		}
	}

	test("a null stats object renders dashes only") {
		val model = formatter.format(null)

		model.sections shouldHaveSize 4
		model.sections.flatMap { it.rows }.forEach { it.value shouldBe dash }
	}
})
