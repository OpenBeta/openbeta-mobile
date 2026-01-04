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

internal class EditAreaContentViewModel(
  private val args: EditAreaContentArgs,
  private val areaRepository: AreaRepository,
  private val navigator: Navigator,
  private val snackbarManager: SnackbarManager,
) : ViewModel(), EditAreaContentActionHandler {

  private val _viewState = MutableStateFlow(
    EditAreaContentViewState(
      content = TextFieldValue(args.content),
    ),
  )
  val viewState = _viewState.asStateFlow()

  override fun onContentChange(content: TextFieldValue) = _viewState.update {
    it.copy(content = content)
  }

  override fun onCloseClick() {
    viewModelScope.launch { navigator.popBackStack() }
  }

  override fun onSaveClick() {
    viewModelScope.launch {
      areaRepository.updateAreaDescription(
        id = args.id,
        description = viewState.value.content.text,
      ).onSuccess {
        navigator.popBackStack()
      }.onFailure {
        snackbarManager.showSnackbar(Res.string.common_generic_error_message)
      }
    }
  }
}
