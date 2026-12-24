package io.openbeta.features.climb.edit

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.retain.retain
import androidx.compose.runtime.setValue
import com.github.michaelbull.result.onErr
import com.github.michaelbull.result.onOk
import io.openbeta.data.climb.ClimbRepository
import io.openbeta.features.climb.edit.EditClimbContentType.Description
import io.openbeta.features.climb.edit.EditClimbContentType.Location
import io.openbeta.features.climb.edit.EditClimbContentType.Protection
import io.openbeta.features.climb.edit.EditClimbContentUiAction.CloseClick
import io.openbeta.features.climb.edit.EditClimbContentUiAction.DiscardConfirmClick
import io.openbeta.features.climb.edit.EditClimbContentUiAction.DiscardDismissClick
import io.openbeta.features.climb.edit.EditClimbContentUiAction.SaveClick
import io.openbeta.notification.snackbar.SnackbarManager
import io.openbeta.ui.common.uimodel.UiModel
import io.openbeta.ui.common.uimodel.retainCoroutineScope
import io.openbeta.util.common.log.log
import kotlinx.coroutines.launch
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.common_generic_error_message

internal class EditClimbContentUiModel(
  private val navKey: EditClimbContentNavKey,
  private val navigator: EditClimbContentNavigator,
  private val climbRepository: ClimbRepository,
  private val snackbarManager: SnackbarManager,
) : UiModel<EditClimbContentUiState> {

  @Composable
  override fun produceState(): EditClimbContentUiState {
    val scope = retainCoroutineScope()
    val contentState = retain { TextFieldState(navKey.content) }
    var loading by retain { mutableStateOf(false) }
    var showingDiscardDialog by retain { mutableStateOf(false) }
    val hasChanges by retain {
      derivedStateOf { contentState.text.toString().trim() != navKey.content.trim() }
    }

    return EditClimbContentUiState(
      contentState = contentState,
      type = navKey.type,
      loading = loading,
      hasChanges = hasChanges,
      showingDiscardDialog = showingDiscardDialog,
      onAction = { action ->
        log.i { "Ui Action: $action" }

        when (action) {
          CloseClick -> if (hasChanges) showingDiscardDialog = true else navigator.goBack()
          DiscardConfirmClick -> {
            showingDiscardDialog = false
            navigator.goBack()
          }

          DiscardDismissClick -> showingDiscardDialog = false
          SaveClick -> if (hasChanges) {
            scope.launch {
              loading = true
              save(contentState.text.toString())
              loading = false
            }
          } else {
            navigator.goBack()
          }
        }
      },
    )
  }

  private suspend fun save(content: String) {
    saveChanges(content).onOk {
      navigator.goBack()
    }.onErr {
      snackbarManager.showSnackbar(Res.string.common_generic_error_message)
    }
  }

  private suspend fun saveChanges(content: String) = when (navKey.type) {
    Description -> climbRepository.updateClimbDescription(
      id = navKey.id,
      description = content,
    )

    Location -> climbRepository.updateClimbLocation(
      id = navKey.id,
      location = content,
    )

    Protection -> climbRepository.updateClimbProtection(
      id = navKey.id,
      protection = content,
    )
  }
}
