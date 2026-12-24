package io.openbeta.features.tick

import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.retain.retain
import androidx.compose.runtime.setValue
import com.github.michaelbull.result.onErr
import com.github.michaelbull.result.onOk
import io.openbeta.data.grade.VScaleGrade
import io.openbeta.data.grade.YdsGrade
import io.openbeta.data.tick.BoulderingAttemptTypes
import io.openbeta.data.tick.RopedAttemptTypes
import io.openbeta.data.tick.TickRepository
import io.openbeta.data.tick.TickStyle
import io.openbeta.data.tick.TickUpdate
import io.openbeta.features.tick.TickUiAction.AttemptTypeChange
import io.openbeta.features.tick.TickUiAction.CloseClick
import io.openbeta.features.tick.TickUiAction.DateClick
import io.openbeta.features.tick.TickUiAction.DatePickerDismiss
import io.openbeta.features.tick.TickUiAction.DateSelected
import io.openbeta.features.tick.TickUiAction.DiscardConfirmClick
import io.openbeta.features.tick.TickUiAction.DiscardDismissClick
import io.openbeta.features.tick.TickUiAction.GradeChange
import io.openbeta.features.tick.TickUiAction.NotesChange
import io.openbeta.features.tick.TickUiAction.SaveClick
import io.openbeta.features.tick.TickUiAction.StyleChange
import io.openbeta.notification.snackbar.SnackbarManager
import io.openbeta.ui.common.uimodel.UiModel
import io.openbeta.ui.common.uimodel.retainCoroutineScope
import io.openbeta.util.common.date.toLocalDate
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.launch
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.common_generic_error_message
import openbeta.features.generated.resources.common_network_error_message
import openbeta.features.generated.resources.tick_dialog_recorded_success_message
import openbeta.features.generated.resources.tick_dialog_updated_success_message
import org.jetbrains.compose.resources.StringResource

internal class TickUiModel(
  private val navKey: TickNavKey,
  private val navigator: TickNavigator,
  private val tickRepository: TickRepository,
  private val snackbarManager: SnackbarManager,
) : UiModel<TickUiState> {

  @Suppress("detekt:CyclomaticComplexMethod")
  @Composable
  override fun produceState(): TickUiState {
    val scope = retainCoroutineScope()
    var date by retain { mutableLongStateOf(navKey.date) }
    var grade by retain { mutableStateOf(navKey.climbGrade) }
    val initialStyle = if (navKey.isBoulder) TickStyle.Boulder else navKey.style
    var selectedStyle by retain { mutableStateOf(initialStyle) }
    var attemptType by retain { mutableStateOf(navKey.attemptType) }
    var notes by retain { mutableStateOf(navKey.notes) }
    var showingDatePicker by retain { mutableStateOf(false) }
    var loading by retain { mutableStateOf(false) }
    var showingDiscardDialog by retain { mutableStateOf(false) }
    val hasChanges by retain {
      derivedStateOf {
        date.toLocalDate() != navKey.date.toLocalDate() ||
          grade != navKey.climbGrade ||
          selectedStyle != initialStyle ||
          attemptType != navKey.attemptType ||
          notes.trim() != navKey.notes.trim()
      }
    }

    return TickUiState(
      editing = navKey.isEditing,
      date = date,
      grades = if (navKey.isBoulder) {
        VScaleGrade.entries.map { it.displayName }
      } else {
        YdsGrade.entries.map { it.displayName }
      },
      selectedGrade = grade,
      styleVisible = !navKey.isBoulder,
      selectedStyle = selectedStyle,
      attemptTypeVisible = navKey.isBoulder || selectedStyle == TickStyle.Lead,
      attemptTypes = (if (navKey.isBoulder) BoulderingAttemptTypes else RopedAttemptTypes).toList(),
      attemptType = attemptType,
      notes = notes,
      showingDatePicker = showingDatePicker,
      loading = loading,
      hasChanges = hasChanges,
      showingDiscardDialog = showingDiscardDialog,
      onAction = { action ->
        log.i { "Ui Action: ${action::class.simpleName.orEmpty()}" }
        when (action) {
          is GradeChange -> grade = action.grade
          is StyleChange -> {
            selectedStyle = action.style
            attemptType = null
          }

          is AttemptTypeChange -> attemptType = action.type
          is NotesChange -> notes = action.notes
          DateClick -> showingDatePicker = true
          is DateSelected -> {
            date = action.date
            showingDatePicker = false
          }

          DatePickerDismiss -> showingDatePicker = false
          CloseClick -> if (hasChanges) showingDiscardDialog = true else navigator.goBack()
          DiscardConfirmClick -> {
            showingDiscardDialog = false
            navigator.goBack()
          }

          DiscardDismissClick -> showingDiscardDialog = false
          SaveClick -> scope.launch {
            loading = true
            val tickUpdate = TickUpdate(
              tickId = navKey.tickId,
              climbId = navKey.climbId,
              climbName = navKey.climbName,
              dateClimbed = date,
              grade = grade,
              style = selectedStyle,
              attemptType = attemptType,
              notes = notes,
            )
            saveTick(tickUpdate).onErr { loading = false }
          }
        }
      },
    )
  }

  private suspend fun saveTick(tickUpdate: TickUpdate): ErrorOr<Unit> = if (navKey.isEditing) {
    tickRepository.updateTick(tickUpdate)
      .onOk { onSaveSuccess(Res.string.tick_dialog_updated_success_message) }
      .onErr { error -> showErrorSnackbar(error) }
  } else {
    tickRepository.addTick(tickUpdate)
      .onOk { onSaveSuccess(Res.string.tick_dialog_recorded_success_message) }
      .onErr { error -> showErrorSnackbar(error) }
  }

  private suspend fun onSaveSuccess(message: StringResource) {
    snackbarManager.showSnackbar(message)
    navigator.goBack()
  }

  private suspend fun showErrorSnackbar(error: Error) {
    val messageRes = if (error is Error.Network) {
      Res.string.common_network_error_message
    } else {
      Res.string.common_generic_error_message
    }
    snackbarManager.showSnackbar(messageRes)
  }
}
