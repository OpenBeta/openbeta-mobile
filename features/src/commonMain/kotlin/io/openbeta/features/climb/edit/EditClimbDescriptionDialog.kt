package io.openbeta.features.climb.edit

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import io.openbeta.data.climb.Climb
import io.openbeta.data.climb.Type
import io.openbeta.features.climb.edit.EditClimbDescriptionUiAction.CloseClick
import io.openbeta.features.climb.edit.EditClimbDescriptionUiAction.DiscardConfirmClick
import io.openbeta.features.climb.edit.EditClimbDescriptionUiAction.DiscardDismissClick
import io.openbeta.features.climb.edit.EditClimbDescriptionUiAction.SaveClick
import io.openbeta.features.climb.edit.EditClimbDescriptionUiState.Loaded
import io.openbeta.features.climb.edit.EditClimbDescriptionUiState.Loading
import io.openbeta.features.common.DiscardChangesDialog
import io.openbeta.ui.common.theme.OpenBetaTheme
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.edit_climb_description_description_label
import openbeta.features.generated.resources.edit_climb_description_dialog_title
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun EditClimbDescriptionDialog(uiState: EditClimbDescriptionUiState) = when (uiState) {
  is Loading -> LoadingContent(uiState = uiState)
  is Loaded -> LoadedContent(uiState = uiState)
}

@Composable
private fun LoadingContent(uiState: Loading) = Scaffold(
  modifier = Modifier.fillMaxSize(),
  topBar = { TopAppBar(onCloseClick = uiState.onCloseClick) },
) { padding ->
  Box(
    modifier = Modifier.fillMaxSize()
      .padding(padding),
    contentAlignment = Alignment.Center,
  ) {
    CircularProgressIndicator()
  }
}

@Composable
private fun LoadedContent(uiState: Loaded) {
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
private fun Content(uiState: Loaded) = Scaffold(
  modifier = Modifier.fillMaxSize(),
  topBar = {
    TopAppBar(
      onCloseClick = { uiState.onAction(CloseClick) },
      actions = {
        SaveButton(
          loading = uiState.saving,
          onClick = { uiState.onAction(SaveClick) },
        )
      },
    )
  },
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
private fun TopAppBar(
  onCloseClick: () -> Unit,
  actions: @Composable RowScope.() -> Unit = {},
) = TopAppBar(
  title = { Text(stringResource(Res.string.edit_climb_description_dialog_title)) },
  navigationIcon = { CloseButton(onClick = onCloseClick) },
  actions = actions,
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
    uiState = Loaded(
      form = remember { ClimbDescriptionForm(previewClimb()) },
      saving = false,
      showingDiscardDialog = false,
      onAction = {},
    ),
  )
}

private fun previewClimb() = Climb(
  id = "climb",
  metadata = Climb.Metadata(
    leftRightIndex = null,
    createdAt = null,
    updatedAt = null,
  ),
  name = "Tower Route",
  pathTokens = emptyList(),
  location = null,
  ancestorIds = emptyList(),
  description = Climb.Description(
    general = "A classic line up the center of the tower.",
    location = "",
    protection = "",
  ),
  length = null,
  boltCount = null,
  fa = "",
  types = listOf(Type.TRAD),
  grade = "5.10a",
  pitches = emptyList(),
)
