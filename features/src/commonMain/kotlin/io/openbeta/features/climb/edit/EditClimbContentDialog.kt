package io.openbeta.features.climb.edit

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.openbeta.features.climb.edit.EditClimbContentType.Description
import io.openbeta.features.climb.edit.EditClimbContentType.Location
import io.openbeta.features.climb.edit.EditClimbContentType.Protection
import io.openbeta.features.climb.edit.EditClimbContentUiAction.CloseClick
import io.openbeta.features.climb.edit.EditClimbContentUiAction.SaveClick
import io.openbeta.features.common.ThemedBasicTextField
import io.openbeta.features.common.icons.Icons
import io.openbeta.features.common.icons.outlined.Close
import io.openbeta.navigation.Screen
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.common_save_button_label
import openbeta.features.generated.resources.edit_climb_description_dialog_title
import openbeta.features.generated.resources.edit_climb_location_dialog_title
import openbeta.features.generated.resources.edit_climb_protection_dialog_title
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Serializable
data class EditClimbContentDialog(
  val id: String,
  val content: String,
  val type: String,
) : Screen {

  @Composable
  override fun Content() {
    val viewModel = koinViewModel<EditClimbContentViewModel> {
      val args = EditClimbContentArgs(
        id = id,
        content = content,
        type = EditClimbContentType.valueOf(type),
      )
      parametersOf(args)
    }

    val viewState by viewModel.viewState.collectAsStateWithLifecycle()

    EditClimbContentDialogContent(
      contentState = viewModel.content,
      type = EditClimbContentType.valueOf(type),
      viewState = viewState,
      onUiAction = viewModel::onUiAction,
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun EditClimbContentDialogContent(
  contentState: TextFieldState,
  type: EditClimbContentType,
  viewState: EditClimbContentViewState,
  onUiAction: (EditClimbContentUiAction) -> Unit,
) = Scaffold(
  modifier = Modifier
    .fillMaxSize()
    .wrapContentHeight(),
  topBar = {
    TopAppBar(
      type = type,
      viewState = viewState,
      onUiAction = onUiAction,
    )
  },
) { padding ->
  val bringIntoViewRequester = remember { BringIntoViewRequester() }
  val coroutineScope = rememberCoroutineScope()

  ThemedBasicTextField(
    modifier = Modifier.fillMaxSize()
      .padding(padding)
      .padding(horizontal = 16.dp)
      .imePadding()
      .verticalScroll(rememberScrollState())
      .bringIntoViewRequester(bringIntoViewRequester),
    onTextLayout = { layoutResult ->
      layoutResult()?.getCursorRect(contentState.selection.start)?.let { cursorRect ->
        coroutineScope.launch { bringIntoViewRequester.bringIntoView(cursorRect) }
      }
    },
    textStyle = MaterialTheme.typography.bodyMedium,
    state = contentState,
    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
  )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TopAppBar(
  type: EditClimbContentType,
  viewState: EditClimbContentViewState,
  onUiAction: (EditClimbContentUiAction) -> Unit,
) = TopAppBar(
  title = {
    Text(
      text = when (type) {
        Description -> stringResource(Res.string.edit_climb_description_dialog_title)
        Location -> stringResource(Res.string.edit_climb_location_dialog_title)
        Protection -> stringResource(Res.string.edit_climb_protection_dialog_title)
      },
    )
  },
  navigationIcon = { CloseButton(onUiAction = onUiAction) },
  actions = { SaveButton(viewState = viewState, onUiAction = onUiAction) },
)

@Composable
private fun CloseButton(onUiAction: (EditClimbContentUiAction) -> Unit) {
  val keyboardController = LocalSoftwareKeyboardController.current
  IconButton(
    onClick = {
      keyboardController?.hide()
      onUiAction(CloseClick)
    },
  ) {
    Icon(
      imageVector = Icons.Outlined.Close,
      contentDescription = null,
    )
  }
}

@Composable
private fun SaveButton(
  viewState: EditClimbContentViewState,
  onUiAction: (EditClimbContentUiAction) -> Unit,
) {
  val keyboardController = LocalSoftwareKeyboardController.current
  TextButton(
    onClick = {
      if (!viewState.loading) {
        keyboardController?.hide()
        onUiAction(SaveClick)
      }
    },
    enabled = !viewState.loading,
  ) {
    if (viewState.loading) {
      CircularProgressIndicator(
        strokeWidth = 2.dp,
        modifier = Modifier.size(ButtonDefaults.IconSize),
      )
    } else {
      Text(stringResource(Res.string.common_save_button_label))
    }
  }
}
