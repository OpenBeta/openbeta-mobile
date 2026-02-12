package io.openbeta.features.area.edit

import androidx.compose.foundation.text.input.TextFieldState
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.openbeta.data.area.AreaRepository
import io.openbeta.features.area.edit.EditAreaContentType.Description
import io.openbeta.features.area.edit.EditAreaContentType.Location
import io.openbeta.features.area.edit.EditAreaContentUiAction.CloseClick
import io.openbeta.features.area.edit.EditAreaContentUiAction.SaveClick
import io.openbeta.util.common.log.log
import io.openbeta.navigation.Navigator
import io.openbeta.notification.snackbar.SnackbarManager
import io.openbeta.util.common.result.onFailure
import io.openbeta.util.common.result.onSuccess
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.common_generic_error_message
import org.jetbrains.compose.resources.getString

internal class EditAreaContentViewModel(
  private val args: EditAreaContentArgs,
  private val areaRepository: AreaRepository,
  private val navigator: Navigator,
  private val snackbarManager: SnackbarManager,
) : ViewModel() {

  val content = TextFieldState(args.content)

  private val _viewState = MutableStateFlow(EditAreaContentViewState())
  val viewState = _viewState.asStateFlow()

  fun onUiAction(action: EditAreaContentUiAction) {
    log.i { "Ui Action: $action" }
    when (action) {
      CloseClick -> onCloseClick()
      SaveClick -> onSaveClick()
    }
  }

  private fun onCloseClick() {
    viewModelScope.launch { navigator.popBackStack() }
  }

  private fun onSaveClick() {
    // Early return if no changes were made.
    if (args.content == content.text.toString().trim()) {
      viewModelScope.launch { navigator.popBackStack() }
    }

    viewModelScope.launch {
      _viewState.update { it.copy(loading = true) }
      saveChanges().onSuccess {
        navigator.popBackStack()
      }.onFailure {
        snackbarManager.showSnackbar(getString(Res.string.common_generic_error_message))
      }
      _viewState.update { it.copy(loading = false) }
    }
  }

  private suspend fun saveChanges() = when (args.type) {
    Description -> saveDescription()
    Location -> saveLocation()
  }

  private suspend fun saveDescription() = areaRepository.updateAreaDescription(
    id = args.id,
    description = content.text.toString(),
  )

  private suspend fun saveLocation() = areaRepository.updateAreaLocation(
    id = args.id,
    location = content.text.toString(),
  )
}
