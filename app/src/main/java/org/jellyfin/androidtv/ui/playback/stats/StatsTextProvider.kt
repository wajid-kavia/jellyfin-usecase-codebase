package org.jellyfin.androidtv.ui.playback.stats

import android.content.res.Resources
import androidx.annotation.StringRes

/** Abstraction over string resources so formatting can be unit tested without an Android runtime. */
interface StatsTextProvider {
	// PUBLIC_INTERFACE
	/** Returns the localized string for [id], formatted with [args]. */
	fun get(@StringRes id: Int, vararg args: Any): String
}

/** [StatsTextProvider] backed by Android [Resources]. */
class ResourcesStatsTextProvider(private val resources: Resources) : StatsTextProvider {
	override fun get(@StringRes id: Int, vararg args: Any): String =
		if (args.isEmpty()) resources.getString(id) else resources.getString(id, *args)
}
