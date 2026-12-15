package io.openbeta.features.area.edit

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Composable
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
import io.openbeta.features.area.edit.EditAreaContentUiAction.SaveClick
import io.openbeta.notification.snackbar.SnackbarManager
import io.openbeta.ui.common.uimodel.UiModel
import io.openbeta.ui.common.uimodel.retainCoroutineScope
import io.openbeta.util.common.log.log
import kotlinx.coroutines.launch
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.common_generic_error_message
import org.jetbrains.compose.resources.getString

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
    var loading by retain { mutableStateOf(false) }

    return EditAreaContentUiState(
      contentState = contentState,
      type = navKey.type,
      loading = loading,
      onAction = { action ->
        log.i { "Ui Action: $action" }

        when (action) {
          CloseClick -> navigator.goBack()
          SaveClick -> if (navKey.content == contentState.text.toString().trim()) {
            navigator.goBack()
          } else {
            scope.launch {
              loading = true
              save(contentState.text.toString())
              loading = false
            }
          }
        }
      },
    )
  }

  private suspend fun save(content: String) {
    saveChanges(content).onOk {
      navigator.goBack()
    }.onErr {
      snackbarManager.showSnackbar(getString(Res.string.common_generic_error_message))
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
