package io.openbeta.features.climb.edit

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.retain.retain
import androidx.compose.runtime.setValue
import com.github.michaelbull.result.Ok
import com.github.michaelbull.result.andThen
import com.github.michaelbull.result.onErr
import com.github.michaelbull.result.onOk
import io.openbeta.data.climb.Climb
import io.openbeta.data.climb.ClimbRepository
import io.openbeta.features.climb.edit.EditClimbDescriptionUiAction.CloseClick
import io.openbeta.features.climb.edit.EditClimbDescriptionUiAction.DiscardConfirmClick
import io.openbeta.features.climb.edit.EditClimbDescriptionUiAction.DiscardDismissClick
import io.openbeta.features.climb.edit.EditClimbDescriptionUiAction.ExpandPitchClick
import io.openbeta.features.climb.edit.EditClimbDescriptionUiAction.PitchGradeChange
import io.openbeta.features.climb.edit.EditClimbDescriptionUiAction.PitchTypeClick
import io.openbeta.features.climb.edit.EditClimbDescriptionUiAction.SaveClick
import io.openbeta.notification.snackbar.SnackbarManager
import io.openbeta.ui.common.uimodel.UiModel
import io.openbeta.ui.common.uimodel.retainCoroutineScope
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.common_generic_error_message

internal class EditClimbDescriptionUiModel(
  private val navKey: EditClimbDescriptionNavKey,
  private val navigator: EditClimbDescriptionNavigator,
  private val climbRepository: ClimbRepository,
  private val snackbarManager: SnackbarManager,
) : UiModel<EditClimbDescriptionUiState> {

  @Composable
  override fun produceState(): EditClimbDescriptionUiState {
    val scope = retainCoroutineScope()
    var climb by retain { mutableStateOf<Climb?>(null) }

    LaunchedEffect(Unit) {
      if (climb == null) {
        climbRepository.getClimb(navKey.climbId).first()
          .onOk { climb = it }
          .onErr {
            showErrorSnackbar()
            navigator.goBack()
          }
      }
    }

    val loadedClimb = climb ?: return EditClimbDescriptionUiState.Loading(onCloseClick = navigator::goBack)
    val form = retain { ClimbDescriptionForm(loadedClimb) }
    var saving by retain { mutableStateOf(false) }
    var showingDiscardDialog by retain { mutableStateOf(false) }

    return EditClimbDescriptionUiState.Loaded(
      form = form,
      saving = saving,
      showingDiscardDialog = showingDiscardDialog,
      onAction = { action ->
        log.i { "Ui Action: $action" }

        when (action) {
          CloseClick -> if (form.hasChanges) showingDiscardDialog = true else navigator.goBack()
          DiscardConfirmClick -> {
            showingDiscardDialog = false
            navigator.goBack()
          }

          DiscardDismissClick -> showingDiscardDialog = false
          SaveClick -> scope.launch {
            saving = true
            save(form)
            saving = false
          }

          is ExpandPitchClick -> form.toggleExpanded(action.index)
          is PitchGradeChange -> form.pitches[action.index].grade = action.grade
          is PitchTypeClick -> form.pitches[action.index].toggleType(action.type)
        }
      },
    )
  }

  private suspend fun save(form: ClimbDescriptionForm) {
    saveDescription(form)
      .andThen { savePitches(form) }
      .onOk { navigator.goBack() }
      .onErr { showErrorSnackbar() }
  }

  private suspend fun saveDescription(form: ClimbDescriptionForm): ErrorOr<Unit> {
    if (!form.hasDescriptionChanges) return Ok(Unit)

    return climbRepository.updateClimbDescription(
      id = navKey.climbId,
      description = form.description,
    )
  }

  private suspend fun savePitches(form: ClimbDescriptionForm): ErrorOr<Unit> {
    if (!form.hasPitchChanges) return Ok(Unit)

    return climbRepository.updateClimbPitches(
      climbId = navKey.climbId,
      pitches = form.pitches.map { it.toPitch() },
    )
  }

  private suspend fun showErrorSnackbar() = snackbarManager.showSnackbar(Res.string.common_generic_error_message)
}
