package io.openbeta.features.climb.edit

import androidx.compose.foundation.text.input.TextFieldState
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.openbeta.util.common.log.log
import io.openbeta.data.climb.ClimbRepository
import io.openbeta.features.climb.edit.EditClimbContentType.Description
import io.openbeta.features.climb.edit.EditClimbContentType.Location
import io.openbeta.features.climb.edit.EditClimbContentType.Protection
import io.openbeta.features.climb.edit.EditClimbContentUiAction.CloseClick
import io.openbeta.features.climb.edit.EditClimbContentUiAction.SaveClick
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

internal class EditClimbContentViewModel(
  private val args: EditClimbContentArgs,
  private val climbRepository: ClimbRepository,
  private val navigator: Navigator,
  private val snackbarManager: SnackbarManager,
) : ViewModel() {

  val content = TextFieldState(args.content)

  private val _viewState = MutableStateFlow(EditClimbContentViewState())
  val viewState = _viewState.asStateFlow()

  fun onUiAction(action: EditClimbContentUiAction) {
    log.i { "Ui Action: $action" }
    when (action) {
      CloseClick -> onCloseClick()
      SaveClick -> onSaveClick()
    }
  }

  private fun onCloseClick() = viewModelScope.launch { navigator.popBackStack() }

  private fun onSaveClick() = viewModelScope.launch {
    // Early return if no changes were made.
    if (args.content == content.text.toString().trim()) {
      viewModelScope.launch { navigator.popBackStack() }
    }

    _viewState.update { it.copy(loading = true) }
    saveChanges().onSuccess {
      navigator.popBackStack()
    }.onFailure {
      snackbarManager.showSnackbar(getString(Res.string.common_generic_error_message))
    }
    _viewState.update { it.copy(loading = false) }
  }

  private suspend fun saveChanges() = when (args.type) {
    Description -> saveDescription()
    Location -> saveLocation()
    Protection -> saveProtection()
  }

  private suspend fun saveDescription() = climbRepository.updateClimbDescription(
    id = args.id,
    description = content.text.toString(),
  )

  private suspend fun saveLocation() = climbRepository.updateClimbLocation(
    id = args.id,
    location = content.text.toString(),
  )

  private suspend fun saveProtection() = climbRepository.updateClimbProtection(
    id = args.id,
    protection = content.text.toString(),
  )
}
