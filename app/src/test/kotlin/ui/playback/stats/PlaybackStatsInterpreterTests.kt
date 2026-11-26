package org.jellyfin.androidtv.ui.playback.stats

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import org.jellyfin.sdk.model.api.MediaProtocol
import org.jellyfin.sdk.model.api.MediaSourceInfo
import org.jellyfin.sdk.model.api.MediaSourceType
import org.jellyfin.sdk.model.api.MediaStream
import org.jellyfin.sdk.model.api.MediaStreamProtocol
import org.jellyfin.sdk.model.api.MediaStreamType
import org.jellyfin.sdk.model.api.PlayMethod
import org.jellyfin.sdk.model.api.VideoRangeType

class PlaybackStatsInterpreterTests : FunSpec({
	fun videoStream(
		width: Int? = 1920,
		height: Int? = 1080,
		codec: String? = "h264",
		bitRate: Int? = 8_000_000,
		frameRate: Float? = 23.976f,
		range: VideoRangeType = VideoRangeType.SDR,
	) = MediaStream(
		type = MediaStreamType.VIDEO,
		index = 0,
		codec = codec,
		width = width,
		height = height,
		bitRate = bitRate,
		realFrameRate = frameRate,
		videoRangeType = range,
		isInterlaced = false,
		isDefault = true,
		isForced = false,
		isHearingImpaired = false,
		isExternal = false,
		isTextSubtitleStream = false,
		supportsExternalStream = false,
	)

	fun audioStream(
		index: Int,
		codec: String? = "eac3",
		channels: Int? = 6,
		layout: String? = "5.1",
		sampleRate: Int? = 48_000,
		bitRate: Int? = 640_000,
		language: String? = "eng",
	) = MediaStream(
		type = MediaStreamType.AUDIO,
		index = index,
		codec = codec,
		channels = channels,
		channelLayout = layout,
		sampleRate = sampleRate,
		bitRate = bitRate,
		language = language,
		isInterlaced = false,
		isDefault = index == 1,
		isForced = false,
		isHearingImpaired = false,
		isExternal = false,
		isTextSubtitleStream = false,
		supportsExternalStream = false,
	)

	fun source(streams: List<MediaStream>, container: String? = "mkv", bitrate: Int? = null) = MediaSourceInfo(
		protocol = MediaProtocol.FILE,
		id = "source",
		type = MediaSourceType.DEFAULT,
		container = container,
		bitrate = bitrate,
		isRemote = false,
		readAtNativeFramerate = false,
		ignoreDts = false,
		ignoreIndex = false,
		genPtsInput = false,
		supportsTranscoding = true,
		supportsDirectStream = true,
		supportsDirectPlay = true,
		isInfiniteStream = false,
		requiresOpening = false,
		requiresClosing = false,
		requiresLooping = false,
		supportsProbing = true,
		mediaStreams = streams,
		mediaAttachments = emptyList(),
		formats = emptyList(),
		requiredHttpHeaders = emptyMap(),
		hasSegments = false,
		transcodingSubProtocol = MediaStreamProtocol.HTTP,
	)

	val fullSnapshot = PlayerSnapshot(
		videoWidth = 1920,
		videoHeight = 1080,
		videoBitrate = 7_900_000,
		videoFrameRate = 24f,
		videoMimeType = "video/avc",
		audioMimeType = "audio/eac3",
		audioChannelCount = 6,
		audioSampleRate = 48_000,
		audioBitrate = 640_000,
		bufferedAheadMs = 15_000,
		droppedFrames = 2,
		bandwidthBps = 30_000_000,
	)

	test("direct play prefers source values and fills every section") {
		val stats = PlaybackStatsInterpreter.interpret(
			playMethod = PlayMethod.DIRECT_PLAY,
			mediaUrl = "http://server/Videos/1/stream?static=true",
			container = "mkv",
			mediaSource = source(listOf(videoStream(), audioStream(1))),
			audioStreamIndex = 1,
			snapshot = fullSnapshot,
			positionMs = 61_000,
			durationMs = 3_600_000,
		)

		stats.playback shouldBe PlaybackSection(PlayMethod.DIRECT_PLAY, emptyList(), "mkv")
		stats.video shouldBe VideoSection(
			sourceWidth = 1920, sourceHeight = 1080, displayWidth = 1920, displayHeight = 1080,
			codec = "H.264", frameRate = 23.976f, currentBitrate = 8_000_000, sourceBitrate = 8_000_000,
			rangeType = "SDR",
		)
		stats.audio shouldBe AudioSection("E-AC3", 6, "5.1", 48_000, 640_000, "eng")
		stats.performance shouldBe PerformanceSection(15_000, 2, 61_000, 3_600_000, 30_000_000)
	}

	test("direct play ignores transcode reasons present in the URL") {
		val stats = PlaybackStatsInterpreter.interpret(
			playMethod = PlayMethod.DIRECT_PLAY,
			mediaUrl = "http://server/stream?TranscodeReasons=ContainerNotSupported",
			container = null,
			mediaSource = null,
			audioStreamIndex = null,
			snapshot = null,
			positionMs = null,
			durationMs = null,
		)

		stats.playback.transcodeReasons shouldBe emptyList()
	}

	test("direct stream keeps the method and source container fallback") {
		val stats = PlaybackStatsInterpreter.interpret(
			playMethod = PlayMethod.DIRECT_STREAM,
			mediaUrl = "http://server/stream",
			container = "  ",
			mediaSource = source(listOf(videoStream()), container = "mp4"),
			audioStreamIndex = null,
			snapshot = fullSnapshot,
			positionMs = 0,
			durationMs = 1000,
		)

		stats.playback.method shouldBe PlayMethod.DIRECT_STREAM
		stats.playback.container shouldBe "mp4"
		stats.playback.transcodeReasons shouldBe emptyList()
		stats.performance.positionMs shouldBe 0
	}

	test("transcode reports reasons and the displayed (decoded) values") {
		val stats = PlaybackStatsInterpreter.interpret(
			playMethod = PlayMethod.TRANSCODE,
			mediaUrl = "http://server/master.m3u8?TranscodeReasons=ContainerBitrateExceedsLimit",
			container = "ts",
			mediaSource = source(
				listOf(
					videoStream(width = 3840, height = 2160, codec = "hevc", bitRate = 20_000_000, range = VideoRangeType.HDR10),
					audioStream(1, codec = "dts", channels = 6, layout = "5.1", bitRate = 1_500_000),
				)
			),
			audioStreamIndex = 1,
			snapshot = PlayerSnapshot(
				videoWidth = 1920,
				videoHeight = 1080,
				videoBitrate = 4_000_000,
				videoFrameRate = 24f,
				videoMimeType = "video/avc",
				audioMimeType = "audio/mp4a-latm",
				audioChannelCount = 2,
				audioSampleRate = 44_100,
				audioBitrate = 192_000,
			),
			positionMs = 10_000,
			durationMs = 60_000,
		)

		stats.playback shouldBe PlaybackSection(PlayMethod.TRANSCODE, listOf("ContainerBitrateExceedsLimit"), "ts")
		stats.video.sourceWidth shouldBe 3840
		stats.video.sourceHeight shouldBe 2160
		stats.video.displayWidth shouldBe 1920
		stats.video.displayHeight shouldBe 1080
		stats.video.codec shouldBe "H.264"
		stats.video.frameRate shouldBe 24f
		stats.video.currentBitrate shouldBe 4_000_000
		stats.video.sourceBitrate shouldBe 20_000_000
		stats.video.rangeType shouldBe "HDR10"
		stats.audio.codec shouldBe "AAC"
		stats.audio.channels shouldBe 2
		// The source layout name ("5.1") must not describe the downmixed output
		stats.audio.channelLayout shouldBe null
		stats.audio.sampleRate shouldBe 44_100
		stats.audio.bitrate shouldBe 192_000
	}

	test("missing inputs yield null fields without throwing") {
		val stats = PlaybackStatsInterpreter.interpret(
			playMethod = null,
			mediaUrl = null,
			container = null,
			mediaSource = null,
			audioStreamIndex = null,
			snapshot = null,
			positionMs = null,
			durationMs = null,
		)

		stats shouldBe PlaybackStats(
			playback = PlaybackSection(null, emptyList(), null),
			video = VideoSection(null, null, null, null, null, null, null, null, null),
			audio = AudioSection(null, null, null, null, null, null),
			performance = PerformanceSection(null, null, null, null, null),
		)
	}

	test("unset sentinels and zero values are treated as unavailable") {
		val stats = PlaybackStatsInterpreter.interpret(
			playMethod = PlayMethod.DIRECT_PLAY,
			mediaUrl = null,
			container = null,
			mediaSource = null,
			audioStreamIndex = null,
			snapshot = PlayerSnapshot(
				videoWidth = -1,
				videoHeight = -1,
				videoBitrate = 0,
				videoFrameRate = -1f,
				audioChannelCount = -1,
				audioSampleRate = -1,
				audioBitrate = 0,
				bufferedAheadMs = 0,
				droppedFrames = -1,
				bandwidthBps = -1,
			),
			positionMs = -1,
			durationMs = 0,
		)

		stats.video shouldBe VideoSection(null, null, null, null, null, null, null, null, null)
		stats.audio shouldBe AudioSection(null, null, null, null, null, null)
		stats.performance shouldBe PerformanceSection(null, null, null, null, null)
	}

	test("player values fill gaps when the server reports no media source") {
		val stats = PlaybackStatsInterpreter.interpret(
			playMethod = PlayMethod.DIRECT_PLAY,
			mediaUrl = null,
			container = "mp4",
			mediaSource = null,
			audioStreamIndex = null,
			snapshot = fullSnapshot,
			positionMs = 1000,
			durationMs = 2000,
		)

		stats.video.sourceWidth shouldBe null
		stats.video.displayWidth shouldBe 1920
		stats.video.displayHeight shouldBe 1080
		stats.video.codec shouldBe "H.264"
		stats.video.currentBitrate shouldBe 7_900_000
		stats.audio.codec shouldBe "E-AC3"
		stats.audio.channels shouldBe 6
	}

	test("selected audio index picks the matching stream") {
		val streams = listOf(
			videoStream(),
			audioStream(1, codec = "eac3", language = "eng"),
			audioStream(2, codec = "aac", channels = 2, layout = "stereo", language = "deu"),
		)

		fun audioFor(index: Int?) = PlaybackStatsInterpreter.interpret(
			PlayMethod.DIRECT_PLAY, null, "mkv", source(streams), index, null, null, null,
		).audio

		audioFor(2).codec shouldBe "AAC"
		audioFor(2).language shouldBe "deu"
		audioFor(2).channelLayout shouldBe "stereo"
		audioFor(1).language shouldBe "eng"
		// No selection known: fall back to the first audio stream
		audioFor(null).codec shouldBe "E-AC3"
		// Selection that matches no stream: nothing is guessed
		audioFor(9).codec shouldBe null
	}

	test("undetermined language is reported as unavailable") {
		val stats = PlaybackStatsInterpreter.interpret(
			PlayMethod.DIRECT_PLAY, null, null,
			source(listOf(audioStream(1, language = "und"))), 1, null, null, null,
		)

		stats.audio.language shouldBe null
	}
})
