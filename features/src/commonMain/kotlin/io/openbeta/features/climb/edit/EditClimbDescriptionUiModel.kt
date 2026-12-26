package io.openbeta.features.climb.edit

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.retain.retain
import androidx.compose.runtime.setValue
import com.github.michaelbull.result.Ok
import com.github.michaelbull.result.onErr
import com.github.michaelbull.result.onOk
import io.openbeta.data.climb.ClimbRepository
import io.openbeta.features.climb.edit.EditClimbDescriptionUiAction.CloseClick
import io.openbeta.features.climb.edit.EditClimbDescriptionUiAction.DiscardConfirmClick
import io.openbeta.features.climb.edit.EditClimbDescriptionUiAction.DiscardDismissClick
import io.openbeta.features.climb.edit.EditClimbDescriptionUiAction.SaveClick
import io.openbeta.notification.snackbar.SnackbarManager
import io.openbeta.ui.common.uimodel.UiModel
import io.openbeta.ui.common.uimodel.retainCoroutineScope
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.ErrorOr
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
    val form = retain { ClimbDescriptionForm(navKey.description) }
    var saving by retain { mutableStateOf(false) }
    var showingDiscardDialog by retain { mutableStateOf(false) }

    return EditClimbDescriptionUiState(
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
        }
      },
    )
  }

  private suspend fun save(form: ClimbDescriptionForm) {
    saveDescription(form)
      .onOk { navigator.goBack() }
      .onErr { showErrorSnackbar() }
  }

  private suspend fun saveDescription(form: ClimbDescriptionForm): ErrorOr<Unit> {
    if (!form.hasChanges) return Ok(Unit)

    return climbRepository.updateClimbDescription(
      id = navKey.climbId,
      description = form.description,
    )
  }

  private suspend fun showErrorSnackbar() = snackbarManager.showSnackbar(Res.string.common_generic_error_message)
}
