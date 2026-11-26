package org.jellyfin.androidtv.ui.playback.stats

import android.content.Context
import android.util.AttributeSet
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.AbstractComposeView
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.flow.MutableStateFlow
import org.jellyfin.androidtv.R
import org.jellyfin.androidtv.ui.base.Text

@Composable
private fun StatsSectionCard(section: StatsSection) {
	Column(modifier = Modifier.widthIn(min = 260.dp)) {
		Text(
			text = section.title,
			color = Color.White,
			fontSize = 18.sp,
			fontWeight = FontWeight.Bold,
		)
		section.rows.forEach { row ->
			Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
				Text(text = row.label + ":", color = Color.White.copy(alpha = 0.7f), fontSize = 18.sp)
				Text(text = row.value, color = Color.White, fontSize = 18.sp)
			}
		}
	}
}

@Composable
private fun PlaybackStatsPanel(visible: Boolean, model: PlaybackStatsUiModel?) {
	AnimatedVisibility(visible && model != null, enter = fadeIn(), exit = fadeOut()) {
		val sections = model?.sections.orEmpty()
		val left = sections.filterIndexed { index, _ -> index % 2 == 0 }
		val right = sections.filterIndexed { index, _ -> index % 2 == 1 }

		Row(
			modifier = Modifier
				.clip(RoundedCornerShape(6.dp))
				.background(colorResource(R.color.popup_menu_background).copy(alpha = 0.7f))
				.padding(12.dp),
			horizontalArrangement = Arrangement.spacedBy(24.dp),
			verticalAlignment = Alignment.Top,
		) {
			Column(verticalArrangement = Arrangement.spacedBy(8.dp)) { left.forEach { StatsSectionCard(it) } }
			Column(verticalArrangement = Arrangement.spacedBy(8.dp)) { right.forEach { StatsSectionCard(it) } }
		}
	}
}

/**
 * Semi-transparent, non-focusable panel that renders the state of a [PlaybackStatsController].
 * It never takes focus or handles input so the player controls keep working underneath.
 */
class PlaybackStatsOverlayView @JvmOverloads constructor(
	context: Context,
	attrs: AttributeSet? = null,
	defStyle: Int = 0,
) : AbstractComposeView(context, attrs, defStyle) {
	private val _controller = MutableStateFlow<PlaybackStatsController?>(null)

	init {
		isFocusable = false
		isClickable = false
		isFocusableInTouchMode = false
	}

	/** The controller whose flows are rendered, or null to render nothing. */
	var controller: PlaybackStatsController?
		get() = _controller.value
		set(value) {
			_controller.value = value
		}

	@Composable
	override fun Content() {
		val controller by _controller.collectAsState()
		val current = controller ?: return
		val visible by current.visible.collectAsState()
		val model by current.uiModel.collectAsState()

		PlaybackStatsPanel(visible, model)
	}
}
