package io.openbeta.features.area.edit

import androidx.compose.foundation.text.input.TextFieldState
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.openbeta.data.area.AreaRepository
import io.openbeta.features.area.edit.EditAreaContentType.Description
import io.openbeta.features.area.edit.EditAreaContentType.Location
import io.openbeta.features.area.edit.EditAreaContentUiAction.CloseClick
import io.openbeta.features.area.edit.EditAreaContentUiAction.SaveClick
import io.openbeta.navigation.Navigator
import io.openbeta.ui.common.snackbar.SnackbarManager
import io.openbeta.util.common.result.onFailure
import io.openbeta.util.common.result.onSuccess
import kotlinx.coroutines.launch
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.common_generic_error_message

internal class EditAreaContentViewModel(
  private val args: EditAreaContentArgs,
  private val areaRepository: AreaRepository,
  private val navigator: Navigator,
  private val snackbarManager: SnackbarManager,
) : ViewModel() {

  val content = TextFieldState(args.content)

  fun onUiAction(action: EditAreaContentUiAction) = when (action) {
    CloseClick -> onCloseClick()
    SaveClick -> onSaveClick()
  }

  private fun onCloseClick() {
    viewModelScope.launch { navigator.popBackStack() }
  }

  private fun onSaveClick() {
    viewModelScope.launch {
      saveChanges().onSuccess {
        navigator.popBackStack()
      }.onFailure {
        snackbarManager.showSnackbar(Res.string.common_generic_error_message)
      }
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
