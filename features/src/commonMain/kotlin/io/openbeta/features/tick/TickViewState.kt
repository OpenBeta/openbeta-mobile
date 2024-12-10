package io.openbeta.features.tick

import androidx.compose.runtime.Immutable
import io.openbeta.data.tick.AttemptType
import io.openbeta.data.tick.TickStyle
import kotlinx.collections.immutable.ImmutableList

@Immutable
internal data class TickViewState(
  val editing: Boolean,
  val date: Long,
  val styles: ImmutableList<TickStyle>,
  val selectedStyle: TickStyle? = null,
  val attemptType: AttemptType? = null,
  val attemptTypeVisible: Boolean = false,
  val notes: String = "",
  val showingDatePicker: Boolean = false,
  val loading: Boolean = false,
)
