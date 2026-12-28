package io.openbeta.features.area.edit

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.retain.retain
import androidx.compose.runtime.setValue
import com.github.michaelbull.result.onErr
import com.github.michaelbull.result.onOk
import io.openbeta.data.area.AreaRepository
import io.openbeta.features.area.edit.EditAreaContentType.Description
import io.openbeta.features.area.edit.EditAreaContentType.Location
import io.openbeta.features.area.edit.EditAreaContentUiAction.CloseClick
import io.openbeta.features.area.edit.EditAreaContentUiAction.DiscardConfirmClick
import io.openbeta.features.area.edit.EditAreaContentUiAction.DiscardDismissClick
import io.openbeta.features.area.edit.EditAreaContentUiAction.SaveClick
import io.openbeta.features.area.edit.EditAreaContentUiAction.TabClick
import io.openbeta.features.common.EditorTab
import io.openbeta.notification.snackbar.SnackbarManager
import io.openbeta.ui.common.uimodel.UiModel
import io.openbeta.ui.common.uimodel.retainCoroutineScope
import io.openbeta.util.common.log.log
import kotlinx.coroutines.launch
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.common_generic_error_message

internal class EditAreaContentUiModel(
  private val navKey: EditAreaContentNavKey,
  private val navigator: EditAreaContentNavigator,
  private val areaRepository: AreaRepository,
  private val snackbarManager: SnackbarManager,
) : UiModel<EditAreaContentUiState> {

  @Composable
  override fun produceState(): EditAreaContentUiState {
    val scope = retainCoroutineScope()
    val contentState = retain { TextFieldState(navKey.content) }
    var selectedTab by retain { mutableStateOf(EditorTab.Edit) }
    var loading by retain { mutableStateOf(false) }
    var showingDiscardDialog by retain { mutableStateOf(false) }
    val hasChanges by retain {
      derivedStateOf { contentState.text.toString().trim() != navKey.content.trim() }
    }

    return EditAreaContentUiState(
      contentState = contentState,
      type = navKey.type,
      selectedTab = selectedTab,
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
          is TabClick -> selectedTab = action.tab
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
    Description -> areaRepository.updateAreaDescription(
      id = navKey.id,
      description = content,
    )

    Location -> areaRepository.updateAreaLocation(
      id = navKey.id,
      location = content,
    )
  }
}
