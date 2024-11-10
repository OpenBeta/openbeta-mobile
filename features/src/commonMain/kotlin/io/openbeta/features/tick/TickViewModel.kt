package io.openbeta.features.tick

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.openbeta.data.climb.Type
import io.openbeta.data.tick.AttemptType
import io.openbeta.data.tick.BoulderingStyles
import io.openbeta.data.tick.RopedStyles
import io.openbeta.data.tick.TickStyle
import io.openbeta.navigation.Navigator
import io.openbeta.util.common.date.toLong
import io.openbeta.util.common.date.today
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal class TickViewModel(
  args: TickArgs,
  private val navigator: Navigator,
) : ViewModel(), TickActionHandler {

  private val _viewState = MutableStateFlow(
    TickViewState(
      date = today().toLong(),
      styles = (if (args.climbType == Type.BOULDERING) BoulderingStyles else RopedStyles).toImmutableList(),
    ),
  )
  val viewState = _viewState.asStateFlow()

  override fun onStyleChange(style: TickStyle) = _viewState.update {
    it.copy(
      selectedStyle = style,
      attemptTypeVisible = style == TickStyle.Lead,
      attemptType = null,
    )
  }

  override fun onAttemptTypeChange(type: AttemptType) = _viewState.update {
    it.copy(
      attemptType = type,
    )
  }

  override fun onNotesChange(notes: String) = _viewState.update {
    it.copy(
      notes = notes,
    )
  }

  override fun onDateClick() = _viewState.update {
    it.copy(
      showingDatePicker = true,
    )
  }

  override fun onDateSelected(date: Long) = _viewState.update {
    it.copy(
      date = date,
      showingDatePicker = false,
    )
  }

  override fun onDatePickerDismiss() = _viewState.update {
    it.copy(
      showingDatePicker = false,
    )
  }

  override fun onSaveClick() {
    viewModelScope.launch { navigator.popBackStack() }
  }

  override fun onDismiss() {
    viewModelScope.launch { navigator.popBackStack() }
  }
}
