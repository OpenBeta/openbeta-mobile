package io.openbeta.features.climb.edit

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import io.openbeta.features.climb.edit.EditClimbContentType.Description
import io.openbeta.features.climb.edit.EditClimbContentType.Location
import io.openbeta.features.climb.edit.EditClimbContentType.Protection
import io.openbeta.features.climb.edit.EditClimbContentUiAction.CloseClick
import io.openbeta.features.climb.edit.EditClimbContentUiAction.DiscardConfirmClick
import io.openbeta.features.climb.edit.EditClimbContentUiAction.DiscardDismissClick
import io.openbeta.features.climb.edit.EditClimbContentUiAction.SaveClick
import io.openbeta.features.common.DiscardChangesDialog
import io.openbeta.features.common.ThemedBasicTextField
import io.openbeta.features.common.icons.Icons
import io.openbeta.features.common.icons.outlined.Close
import kotlinx.coroutines.launch
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.common_save_button_label
import openbeta.features.generated.resources.edit_climb_description_dialog_title
import openbeta.features.generated.resources.edit_climb_location_dialog_title
import openbeta.features.generated.resources.edit_climb_protection_dialog_title
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun EditClimbContentDialog(uiState: EditClimbContentUiState) {
  NavigationBackHandler(
    state = rememberNavigationEventState(currentInfo = NavigationEventInfo.None),
    isBackEnabled = uiState.hasChanges,
    onBackCompleted = { uiState.onAction(CloseClick) },
  )

  Content(uiState = uiState)

  if (uiState.showingDiscardDialog) {
    DiscardChangesDialog(
      onConfirm = { uiState.onAction(DiscardConfirmClick) },
      onDismiss = { uiState.onAction(DiscardDismissClick) },
    )
  }
}

@Composable
private fun Content(uiState: EditClimbContentUiState) = Scaffold(
  modifier = Modifier
    .fillMaxSize()
    .wrapContentHeight(),
  topBar = { TopAppBar(uiState = uiState) },
) { padding ->
  val bringIntoViewRequester = remember { BringIntoViewRequester() }
  val coroutineScope = rememberCoroutineScope()

  ThemedBasicTextField(
    modifier = Modifier.fillMaxSize()
      .padding(padding)
      .consumeWindowInsets(padding)
      .padding(horizontal = 16.dp)
      .imePadding()
      .verticalScroll(rememberScrollState())
      .bringIntoViewRequester(bringIntoViewRequester),
    onTextLayout = { layoutResult ->
      layoutResult()?.getCursorRect(uiState.contentState.selection.start)?.let { cursorRect ->
        coroutineScope.launch { bringIntoViewRequester.bringIntoView(cursorRect) }
      }
    },
    textStyle = MaterialTheme.typography.bodyMedium,
    state = uiState.contentState,
    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
  )
}

@Composable
private fun TopAppBar(uiState: EditClimbContentUiState) = TopAppBar(
  title = {
    Text(
      text = when (uiState.type) {
        Description -> stringResource(Res.string.edit_climb_description_dialog_title)
        Location -> stringResource(Res.string.edit_climb_location_dialog_title)
        Protection -> stringResource(Res.string.edit_climb_protection_dialog_title)
      },
    )
  },
  navigationIcon = { CloseButton(onClick = { uiState.onAction(CloseClick) }) },
  actions = { SaveButton(loading = uiState.loading, onClick = { uiState.onAction(SaveClick) }) },
)

@Composable
internal fun CloseButton(onClick: () -> Unit) {
  val keyboardController = LocalSoftwareKeyboardController.current
  IconButton(
    onClick = {
      keyboardController?.hide()
      onClick()
    },
  ) {
    Icon(
      imageVector = Icons.Outlined.Close,
      contentDescription = null,
    )
  }
}

@Composable
internal fun SaveButton(
  loading: Boolean,
  onClick: () -> Unit,
) {
  val keyboardController = LocalSoftwareKeyboardController.current
  TextButton(
    onClick = {
      if (!loading) {
        keyboardController?.hide()
        onClick()
      }
    },
    enabled = !loading,
  ) {
    if (loading) {
      CircularProgressIndicator(
        strokeWidth = 2.dp,
        modifier = Modifier.size(ButtonDefaults.IconSize),
      )
    } else {
      Text(stringResource(Res.string.common_save_button_label))
    }
  }
}
