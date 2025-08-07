package io.openbeta.features.area.edit

import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.openbeta.data.area.AreaRepository
import io.openbeta.navigation.Navigator
import io.openbeta.ui.common.snackbar.SnackbarManager
import io.openbeta.util.common.result.onFailure
import io.openbeta.util.common.result.onSuccess
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.common_generic_error_message

internal class EditAreaDescriptionViewModel(
  private val args: EditAreaDescriptionArgs,
  private val areaRepository: AreaRepository,
  private val navigator: Navigator,
  private val snackbarManager: SnackbarManager,
) : ViewModel(), EditAreaDescriptionActionHandler {

  private val _viewState = MutableStateFlow(
    EditAreaDescriptionViewState(
      description = TextFieldValue(args.description),
    ),
  )
  val viewState = _viewState.asStateFlow()

  override fun onDescriptionChange(description: TextFieldValue) = _viewState.update {
    it.copy(
      description = description,
    )
  }

  override fun onCloseClick() {
    viewModelScope.launch { navigator.popBackStack() }
  }

  override fun onSaveClick() {
    viewModelScope.launch {
      areaRepository.updateAreaDescription(
        id = args.id,
        description = viewState.value.description.text,
      ).onSuccess {
        navigator.popBackStack()
      }.onFailure {
        snackbarManager.showSnackbar(Res.string.common_generic_error_message)
      }
    }
  }
}
