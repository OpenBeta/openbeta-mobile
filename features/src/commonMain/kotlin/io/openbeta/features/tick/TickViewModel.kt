package io.openbeta.features.tick

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.openbeta.data.tick.AttemptType
import io.openbeta.data.tick.BoulderingAttemptTypes
import io.openbeta.data.tick.RopedAttemptTypes
import io.openbeta.data.tick.TickRepository
import io.openbeta.data.tick.TickStyle
import io.openbeta.data.tick.TickUpdate
import io.openbeta.navigation.Navigator
import io.openbeta.notification.snackbar.SnackbarManager
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.result.onFailure
import io.openbeta.util.common.result.onSuccess
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.common_generic_error_message
import openbeta.features.generated.resources.common_network_error_message
import openbeta.features.generated.resources.tick_dialog_recorded_success_message
import openbeta.features.generated.resources.tick_dialog_updated_success_message
import org.jetbrains.compose.resources.getString

internal class TickViewModel(
  private val args: TickArgs,
  private val navigator: Navigator,
  private val tickRepository: TickRepository,
  private val snackbarManager: SnackbarManager,
) : ViewModel(), TickActionHandler {

  private val _viewState = MutableStateFlow(
    TickViewState(
      editing = args.editing,
      date = args.date,
      styleVisible = !args.isBoulder,
      selectedStyle = if (args.isBoulder) TickStyle.Boulder else args.style,
      attemptTypeVisible = args.style == TickStyle.Lead || args.isBoulder,
      attemptTypes = (if (args.isBoulder) BoulderingAttemptTypes else RopedAttemptTypes).toImmutableList(),
      attemptType = args.attemptType,
      notes = args.notes,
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
    _viewState.update {
      it.copy(loading = true)
    }
    if (args.editing) {
      updateTick()
    } else {
      recordTick()
    }
  }

  private fun recordTick() = viewModelScope.launch {
    val tickUpdate = TickUpdate(
      climbId = args.climbId,
      climbName = args.climbName,
      dateClimbed = viewState.value.date,
      grade = args.climbGrade,
      style = viewState.value.selectedStyle,
      attemptType = viewState.value.attemptType,
      notes = viewState.value.notes,
    )
    tickRepository.addTick(tickUpdate)
      .onSuccess { onRecordTickSuccess() }
      .onFailure(::onRecordTickFailure)
  }

  private fun onRecordTickSuccess() = viewModelScope.launch {
    snackbarManager.showSnackbar(getString(Res.string.tick_dialog_recorded_success_message))
    navigator.popBackStack()
  }

  private fun onRecordTickFailure(error: Error) {
    _viewState.update {
      it.copy(loading = false)
    }
    showSnackbarError(error)
  }

  private fun updateTick() = viewModelScope.launch {
    val tickUpdate = TickUpdate(
      tickId = args.tickId,
      climbId = args.climbId,
      climbName = args.climbName,
      dateClimbed = viewState.value.date,
      grade = args.climbGrade,
      style = viewState.value.selectedStyle,
      attemptType = viewState.value.attemptType,
      notes = viewState.value.notes,
    )
    tickRepository.updateTick(tickUpdate)
      .onSuccess { onUpdateTickSuccess() }
      .onFailure(::onUpdateTickFailure)
  }

  private fun onUpdateTickSuccess() = viewModelScope.launch {
    snackbarManager.showSnackbar(getString(Res.string.tick_dialog_updated_success_message))
    navigator.popBackStack()
  }

  private fun onUpdateTickFailure(error: Error) {
    _viewState.update {
      it.copy(loading = false)
    }
    showSnackbarError(error)
  }

  private fun showSnackbarError(error: Error) = viewModelScope.launch {
    val messageRes = if (error is Error.Network) {
      Res.string.common_network_error_message
    } else {
      Res.string.common_generic_error_message
    }
    snackbarManager.showSnackbar(getString(messageRes))
  }

  override fun onCloseClick() {
    viewModelScope.launch { navigator.popBackStack() }
  }
}
