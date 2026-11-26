@file:JvmName("PlaybackStatsControllerFactory")

package org.jellyfin.androidtv.ui.playback.stats

import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import org.jellyfin.androidtv.preference.UserPreferences
import org.jellyfin.androidtv.ui.playback.PlaybackController
import org.koin.android.ext.android.inject

// PUBLIC_INTERFACE
/**
 * Creates a [PlaybackStatsController] bound to the fragment's view lifecycle scope (main dispatcher).
 * The controller starts hidden; call [applyInitialPlaybackStatsVisibility] to honour the saved preference.
 */
fun createPlaybackStatsController(fragment: Fragment, playbackController: PlaybackController): PlaybackStatsController {
	val reader = PlayerSnapshotReader(fragment.requireContext(), playbackController)
	val formatter = PlaybackStatsFormatter(ResourcesStatsTextProvider(fragment.resources))
	return PlaybackStatsController(
		scope = fragment.viewLifecycleOwner.lifecycleScope,
		sampler = { reader.read() },
		formatter = formatter,
	)
}

// PUBLIC_INTERFACE
/** Shows the stats panel when the "Playback stats overlay" preference is enabled. */
fun applyInitialPlaybackStatsVisibility(fragment: Fragment, controller: PlaybackStatsController) {
	val userPreferences by fragment.inject<UserPreferences>()
	if (userPreferences[UserPreferences.playbackStatsOverlayEnabled]) controller.setVisible(true)
}
