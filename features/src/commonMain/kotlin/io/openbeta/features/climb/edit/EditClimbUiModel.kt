package io.openbeta.features.climb.edit

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.retain.retain
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.github.michaelbull.result.onErr
import com.github.michaelbull.result.onOk
import io.openbeta.data.climb.Climb
import io.openbeta.data.climb.ClimbRepository
import io.openbeta.data.settings.SettingsRepository
import io.openbeta.features.climb.edit.EditClimbUiAction.CloseClick
import io.openbeta.features.climb.edit.EditClimbUiAction.DiscardConfirmClick
import io.openbeta.features.climb.edit.EditClimbUiAction.DiscardDismissClick
import io.openbeta.features.climb.edit.EditClimbUiAction.GradeChange
import io.openbeta.features.climb.edit.EditClimbUiAction.SaveClick
import io.openbeta.features.climb.edit.EditClimbUiAction.TypeClick
import io.openbeta.notification.snackbar.SnackbarManager
import io.openbeta.ui.common.uimodel.UiModel
import io.openbeta.ui.common.uimodel.retainCoroutineScope
import io.openbeta.util.common.log.log
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.common_generic_error_message

internal class EditClimbUiModel(
  private val navKey: EditClimbNavKey,
  private val navigator: EditClimbNavigator,
  private val climbRepository: ClimbRepository,
  private val settingsRepository: SettingsRepository,
  private val snackbarManager: SnackbarManager,
) : UiModel<EditClimbUiState> {

  @Composable
  override fun produceState(): EditClimbUiState {
    val scope = retainCoroutineScope()
    val lengthUnit by settingsRepository.lengthUnit.collectAsStateWithLifecycle()
    val climb = loadClimb() ?: return EditClimbUiState.Loading(onCloseClick = navigator::goBack)
    val form = retain {
      ClimbForm(
        climb = climb,
        lengthUnit = lengthUnit,
      )
    }
    var saving by retain { mutableStateOf(false) }
    var showingErrors by retain { mutableStateOf(false) }
    var showingDiscardDialog by retain { mutableStateOf(false) }

    return EditClimbUiState.Loaded(
      form = form,
      saving = saving,
      showingErrors = showingErrors,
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
          SaveClick -> when {
            !form.hasChanges -> navigator.goBack()
            !form.isValid -> showingErrors = true
            else -> scope.launch {
              saving = true
              save(form)
              saving = false
            }
          }

          is TypeClick -> form.toggleType(action.type)
          is GradeChange -> form.grade = action.grade
        }
      },
    )
  }

  @Composable
  private fun loadClimb(): Climb? {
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

    return climb
  }

  private suspend fun save(form: ClimbForm) {
    climbRepository.updateClimbDetails(
      id = navKey.climbId,
      name = form.name,
      types = form.types.sorted(),
      grade = form.grade,
      length = form.newHeight,
      boltCount = form.boltCount,
    )
      .onOk { navigator.goBack() }
      .onErr { showErrorSnackbar() }
  }

  private suspend fun showErrorSnackbar() = snackbarManager.showSnackbar(Res.string.common_generic_error_message)
}
