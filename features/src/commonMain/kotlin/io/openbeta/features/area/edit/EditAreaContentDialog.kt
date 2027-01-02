package io.openbeta.features.area.edit

import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.text.input.TextFieldState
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
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import io.openbeta.features.area.edit.EditAreaContentType.Description
import io.openbeta.features.area.edit.EditAreaContentType.Location
import io.openbeta.features.area.edit.EditAreaContentUiAction.CloseClick
import io.openbeta.features.area.edit.EditAreaContentUiAction.DiscardConfirmClick
import io.openbeta.features.area.edit.EditAreaContentUiAction.DiscardDismissClick
import io.openbeta.features.area.edit.EditAreaContentUiAction.SaveClick
import io.openbeta.features.area.edit.EditAreaContentUiAction.TabClick
import io.openbeta.features.common.DiscardChangesDialog
import io.openbeta.features.common.EditorTab
import io.openbeta.features.common.EditorTabRow
import io.openbeta.features.common.MarkdownView
import io.openbeta.features.common.ThemedBasicTextField
import io.openbeta.features.common.icons.Icons
import io.openbeta.features.common.icons.outlined.Close
import io.openbeta.ui.common.theme.OpenBetaTheme
import kotlinx.coroutines.launch
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.common_save_button_label
import openbeta.features.generated.resources.edit_area_description_dialog_title
import openbeta.features.generated.resources.edit_area_location_dialog_title
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun EditAreaContentDialog(uiState: EditAreaContentUiState) {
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
private fun Content(uiState: EditAreaContentUiState) = Scaffold(
  modifier = Modifier
    .fillMaxSize()
    .wrapContentHeight(),
  topBar = {
    Column {
      TopAppBar(uiState = uiState)

      if (uiState.type == Description) {
        EditorTabRow(
          selectedTab = uiState.selectedTab,
          onTabClick = { uiState.onAction(TabClick(it)) },
        )
      }
    }
  },
) { padding ->
  val contentModifier = Modifier.fillMaxSize()
    .padding(padding)
    .consumeWindowInsets(padding)

  when (uiState.selectedTab) {
    EditorTab.Edit -> ContentField(
      modifier = contentModifier,
      uiState = uiState,
    )

    EditorTab.Preview -> MarkdownView(
      modifier = contentModifier
        .verticalScroll(rememberScrollState())
        .padding(16.dp),
      text = uiState.contentState.text.toString(),
    )
  }
}

@Composable
private fun ContentField(
  uiState: EditAreaContentUiState,
  modifier: Modifier = Modifier,
) {
  val bringIntoViewRequester = remember { BringIntoViewRequester() }
  val coroutineScope = rememberCoroutineScope()

  ThemedBasicTextField(
    modifier = modifier
      .padding(horizontal = 16.dp)
      .imePadding()
      .verticalScroll(rememberScrollState())
      .padding(vertical = 16.dp)
      .bringIntoViewRequester(bringIntoViewRequester),
    onTextLayout = { layoutResult ->
      layoutResult()?.getCursorRect(uiState.contentState.selection.start)?.let { cursorRect ->
        coroutineScope.launch { bringIntoViewRequester.bringIntoView(cursorRect) }
      }
    },
    textStyle = MaterialTheme.typography.bodyMedium,
    state = uiState.contentState,
    enabled = !uiState.loading,
    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
  )
}

@Composable
private fun TopAppBar(uiState: EditAreaContentUiState) = TopAppBar(
  title = {
    Text(
      text = when (uiState.type) {
        Description -> stringResource(Res.string.edit_area_description_dialog_title)
        Location -> stringResource(Res.string.edit_area_location_dialog_title)
      },
    )
  },
  navigationIcon = { CloseButton(onClick = { uiState.onAction(CloseClick) }) },
  actions = { SaveButton(loading = uiState.loading, onClick = { uiState.onAction(SaveClick) }) },
)

@Composable
private fun CloseButton(onClick: () -> Unit) {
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
private fun SaveButton(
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

@PreviewLightDark
@Composable
private fun EditTabPreview() = OpenBetaTheme {
  Content(uiState = previewUiState(selectedTab = EditorTab.Edit))
}

@PreviewLightDark
@Composable
private fun PreviewTabPreview() = OpenBetaTheme {
  Content(uiState = previewUiState(selectedTab = EditorTab.Preview))
}

private fun previewUiState(selectedTab: EditorTab) = EditAreaContentUiState(
  contentState = TextFieldState(
    """
      ## Approach
      Follow the **main trail** for about a mile, then turn *left* at the creek.

      - Bring a 70m rope
      - The walls get shade after noon
    """.trimIndent(),
  ),
  type = Description,
  selectedTab = selectedTab,
  loading = false,
  hasChanges = false,
  showingDiscardDialog = false,
  onAction = {},
)
