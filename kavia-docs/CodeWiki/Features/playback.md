[CodeWiki](../index.md) / [Features](index.md)

# Playback (AREA-PLAY)

| ID | Feature | Capabilities | Evidence |
|---|---|---|---|
| FEAT-PLAY-VIDEO | Video playback | Playback overlay, seek, skip back/forward lengths, speed and quality controls, zoom mode, resume | `ui/playback/*`, `ui/player/video/*` |
| FEAT-PLAY-AUDIO | Audio playback | Now-playing screen, audio queue, album/track/instant-mix queues, lyrics | `AudioNowPlayingFragment`, `playback/jellyfin/queue/*`, `lyrics/*` |
| FEAT-PLAY-PHOTO | Photo player | Photo slideshow with album sort order and autoplay | `ui/player/photo/*` |
| FEAT-PLAY-QUEUE | Queue and ordering | Default, random, shuffle order; repeat modes; paged queues; episode queue | `playback/core/queue/*`, `EpisodeQueueSupplier` |
| FEAT-PLAY-STREAM | Stream resolution | Direct play vs conversion using device profile, bitrate, codec and HDR settings | `JellyfinMediaStreamResolver`, `util/profile/*`, `settings/screen/playback/*` |
| FEAT-PLAY-TRACKS | Subtitles and audio tracks | Track mapping, subtitle styling, libass for ASS/SSA | `mediastream/tracks.kt`, `ExoPlayer mapping/subtitle.kt`, `settings/screen/customization/subtitle` |
| FEAT-PLAY-SEGMENTS | Media segments | Skip intros (INTRO configured by the app) | `MediaSegmentService`, `ui/playback/segment` |
| FEAT-PLAY-NEXTUP | Next up and still watching | Next episode prompt, inactivity prompt | `ui/playback/nextup`, `stillwatching` |
| FEAT-PLAY-SESSION | Session reporting | Play session reporting and socket service | `PlaySessionService`, `PlaySessionSocketService` |
| FEAT-PLAY-EXTERNAL | External players | VLC, MX, MPV, Vimu and default external player APIs | `AppModule`, `ExternalPlayerActivity` |
| FEAT-PLAY-MEDIASESSION | System media session | Media3 session and notification | `playback/media3/session` |
