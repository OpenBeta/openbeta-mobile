package io.openbeta.features.climb.edit

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import io.openbeta.features.climb.edit.EditClimbDescriptionUiAction.CloseClick
import io.openbeta.features.climb.edit.EditClimbDescriptionUiAction.DiscardConfirmClick
import io.openbeta.features.climb.edit.EditClimbDescriptionUiAction.DiscardDismissClick
import io.openbeta.features.climb.edit.EditClimbDescriptionUiAction.SaveClick
import io.openbeta.features.common.DiscardChangesDialog
import io.openbeta.ui.common.theme.OpenBetaTheme
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.edit_climb_description_description_label
import openbeta.features.generated.resources.edit_climb_description_dialog_title
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun EditClimbDescriptionDialog(uiState: EditClimbDescriptionUiState) {
  NavigationBackHandler(
    state = rememberNavigationEventState(currentInfo = NavigationEventInfo.None),
    isBackEnabled = uiState.form.hasChanges,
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
private fun Content(uiState: EditClimbDescriptionUiState) = Scaffold(
  modifier = Modifier.fillMaxSize(),
  topBar = { TopAppBar(uiState = uiState) },
) { padding ->
  Column(
    modifier = Modifier.fillMaxSize()
      .padding(padding)
      .consumeWindowInsets(padding)
      .imePadding()
      .verticalScroll(rememberScrollState())
      .padding(16.dp),
  ) {
    DescriptionField(
      state = uiState.form.descriptionState,
      enabled = !uiState.saving,
    )
  }
}

@Composable
private fun TopAppBar(uiState: EditClimbDescriptionUiState) = TopAppBar(
  title = { Text(stringResource(Res.string.edit_climb_description_dialog_title)) },
  navigationIcon = { CloseButton(onClick = { uiState.onAction(CloseClick) }) },
  actions = {
    SaveButton(
      loading = uiState.saving,
      onClick = { uiState.onAction(SaveClick) },
    )
  },
)

@Composable
private fun DescriptionField(
  state: TextFieldState,
  enabled: Boolean,
  modifier: Modifier = Modifier,
) = OutlinedTextField(
  modifier = modifier.fillMaxWidth(),
  state = state,
  enabled = enabled,
  label = { Text(stringResource(Res.string.edit_climb_description_description_label)) },
  lineLimits = TextFieldLineLimits.MultiLine(minHeightInLines = 3),
)

@PreviewLightDark
@Composable
private fun ContentPreview() = OpenBetaTheme {
  Content(
    uiState = EditClimbDescriptionUiState(
      form = remember { ClimbDescriptionForm("A classic line up the center of the tower.") },
      saving = false,
      showingDiscardDialog = false,
      onAction = {},
    ),
  )
}
