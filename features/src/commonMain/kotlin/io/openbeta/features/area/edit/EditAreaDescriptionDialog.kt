package io.openbeta.features.area.edit

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.openbeta.navigation.Screen
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.common_save_button_label
import openbeta.features.generated.resources.edit_area_description_dialog_title
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

private val LocalActionHandler = compositionLocalOf<EditAreaDescriptionActionHandler> {
  object : EditAreaDescriptionActionHandler {}
}

@Serializable
data class EditAreaDescriptionDialog(
  val id: String,
  val description: String,
) : Screen {

  @Composable
  override fun Content() {
    val viewModel = koinViewModel<EditAreaDescriptionViewModel> {
      val args = EditAreaDescriptionArgs(
        id = id,
        description = description,
      )
      parametersOf(args)
    }
    val viewState by viewModel.viewState.collectAsStateWithLifecycle()

    CompositionLocalProvider(LocalActionHandler provides viewModel) {
      EditAreaDescriptionDialogContent(viewState = viewState)
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun EditAreaDescriptionDialogContent(viewState: EditAreaDescriptionViewState) = Scaffold(
  modifier = Modifier
    .fillMaxSize()
    .wrapContentHeight(),
  topBar = { TopAppBar() },
) { padding ->
  val actionHandler = LocalActionHandler.current
  val bringIntoViewRequester = remember { BringIntoViewRequester() }
  val coroutineScope = rememberCoroutineScope()
  BasicTextField(
    modifier = Modifier.fillMaxSize()
      .padding(padding)
      .padding(horizontal = 16.dp)
      .imePadding()
      .verticalScroll(rememberScrollState())
      .bringIntoViewRequester(bringIntoViewRequester),
    onTextLayout = {
      val cursorRect = it.getCursorRect(viewState.description.selection.start)
      coroutineScope.launch { bringIntoViewRequester.bringIntoView(cursorRect) }
    },
    textStyle = MaterialTheme.typography.bodyMedium,
    value = viewState.description,
    onValueChange = { actionHandler.onDescriptionChange(it) },
    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
  )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TopAppBar() = TopAppBar(
  title = { Text(stringResource(Res.string.edit_area_description_dialog_title)) },
  navigationIcon = { CloseButton() },
  actions = { SaveButton() },
)

@Composable
private fun CloseButton() {
  val keyboardController = LocalSoftwareKeyboardController.current
  val actionHandler = LocalActionHandler.current
  IconButton(
    onClick = {
      keyboardController?.hide()
      actionHandler.onCloseClick()
    },
  ) {
    Icon(
      imageVector = Icons.Outlined.Close,
      contentDescription = null,
    )
  }
}

@Composable
private fun SaveButton() {
  val keyboardController = LocalSoftwareKeyboardController.current
  val actionHandler = LocalActionHandler.current
  TextButton(
    onClick = {
      keyboardController?.hide()
      actionHandler.onSaveClick()
    },
  ) {
    Text(stringResource(Res.string.common_save_button_label))
  }
}
