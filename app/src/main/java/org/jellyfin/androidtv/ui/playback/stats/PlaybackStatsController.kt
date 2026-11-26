package org.jellyfin.androidtv.ui.playback.stats

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import timber.log.Timber

/**
 * Owns the visibility of the playback stats panel and a sampling job that exists only while visible.
 *
 * [scope] must run on the main dispatcher because ExoPlayer may only be accessed from its application thread.
 * [sampler] returns the current stats (or null when unavailable).
 */
class PlaybackStatsController(
	private val scope: CoroutineScope,
	private val sampler: () -> PlaybackStats?,
	private val formatter: PlaybackStatsFormatter,
	private val interval: Long = SAMPLE_INTERVAL_MS,
) {
	private val _visible = MutableStateFlow(false)
	private val _uiModel = MutableStateFlow<PlaybackStatsUiModel?>(null)
	private var job: Job? = null

	/** Whether the panel is currently shown. */
	val visible: StateFlow<Boolean> get() = _visible

	/** The latest formatted stats; null while hidden. */
	val uiModel: StateFlow<PlaybackStatsUiModel?> get() = _uiModel

	// PUBLIC_INTERFACE
	/** Toggles the panel. */
	fun toggle() = setVisible(!_visible.value)

	// PUBLIC_INTERFACE
	/** Shows or hides the panel. Showing samples immediately and then once per interval; hiding cancels sampling. */
	fun setVisible(visible: Boolean) {
		if (visible == _visible.value && (job?.isActive == true) == visible) return
		job?.cancel()
		job = null
		_visible.value = visible

		if (!visible) {
			_uiModel.value = null
			return
		}

		sample()
		job = scope.launch {
			while (isActive) {
				delay(interval)
				sample()
			}
		}
	}

	// PUBLIC_INTERFACE
	/** Stops sampling and hides the panel. Safe to call repeatedly. */
	fun release() = setVisible(false)

	private fun sample() {
		// Never let a sampling failure crash playback
		_uiModel.value = try {
			formatter.format(sampler())
		} catch (error: Exception) {
			Timber.w(error, "Unable to sample playback stats")
			formatter.format(null)
		}
	}

	companion object {
		const val SAMPLE_INTERVAL_MS = 1_000L
	}
}
