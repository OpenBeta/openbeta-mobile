package io.openbeta.features.profile.edit

import androidx.compose.foundation.layout.Arrangement.Absolute.spacedBy
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import io.openbeta.features.climb.edit.CloseButton
import io.openbeta.features.climb.edit.SaveButton
import io.openbeta.features.common.DiscardChangesDialog
import io.openbeta.features.profile.edit.EditProfileUiAction.CloseClick
import io.openbeta.features.profile.edit.EditProfileUiAction.DiscardConfirmClick
import io.openbeta.features.profile.edit.EditProfileUiAction.DiscardDismissClick
import io.openbeta.features.profile.edit.EditProfileUiAction.SaveClick
import io.openbeta.ui.common.theme.OpenBetaTheme
import io.openbeta.util.common.error.Error.UsernameError
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.edit_profile_screen_bio_label
import openbeta.features.generated.resources.edit_profile_screen_name_label
import openbeta.features.generated.resources.edit_profile_screen_title
import openbeta.features.generated.resources.edit_profile_screen_username_format_error
import openbeta.features.generated.resources.edit_profile_screen_username_label
import openbeta.features.generated.resources.edit_profile_screen_username_message
import openbeta.features.generated.resources.edit_profile_screen_username_reserved_error
import openbeta.features.generated.resources.edit_profile_screen_username_taken_error
import openbeta.features.generated.resources.edit_profile_screen_username_wait_error
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun EditProfileScreen(uiState: EditProfileUiState) {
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
private fun Content(uiState: EditProfileUiState) = Scaffold(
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
    verticalArrangement = spacedBy(16.dp),
  ) {
    NameField(uiState = uiState)
    UsernameField(uiState = uiState)
    BioField(uiState = uiState)
  }
}

@Composable
private fun TopAppBar(uiState: EditProfileUiState) = TopAppBar(
  title = { Text(stringResource(Res.string.edit_profile_screen_title)) },
  navigationIcon = { CloseButton(onClick = { uiState.onAction(CloseClick) }) },
  actions = {
    SaveButton(
      loading = uiState.saving,
      onClick = { uiState.onAction(SaveClick) },
    )
  },
)

@Composable
private fun NameField(
  uiState: EditProfileUiState,
  modifier: Modifier = Modifier,
) = OutlinedTextField(
  modifier = modifier.fillMaxWidth(),
  state = uiState.form.nameState,
  enabled = !uiState.saving,
  label = { Text(stringResource(Res.string.edit_profile_screen_name_label)) },
  keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
  lineLimits = TextFieldLineLimits.SingleLine,
)

@Composable
private fun UsernameField(
  uiState: EditProfileUiState,
  modifier: Modifier = Modifier,
) {
  val error = uiState.form.usernameError

  OutlinedTextField(
    modifier = modifier.fillMaxWidth(),
    state = uiState.form.usernameState,
    enabled = !uiState.saving,
    label = { Text(stringResource(Res.string.edit_profile_screen_username_label)) },
    isError = error != null,
    supportingText = {
      Text(error?.message() ?: stringResource(Res.string.edit_profile_screen_username_message))
    },
    keyboardOptions = KeyboardOptions(autoCorrectEnabled = false),
    lineLimits = TextFieldLineLimits.SingleLine,
  )
}

@Composable
private fun BioField(
  uiState: EditProfileUiState,
  modifier: Modifier = Modifier,
) = OutlinedTextField(
  modifier = modifier.fillMaxWidth(),
  state = uiState.form.bioState,
  enabled = !uiState.saving,
  label = { Text(stringResource(Res.string.edit_profile_screen_bio_label)) },
  keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
  lineLimits = TextFieldLineLimits.MultiLine(minHeightInLines = 3),
)

@Composable
private fun UsernameError.message() = when (this) {
  UsernameError.InvalidFormat -> stringResource(Res.string.edit_profile_screen_username_format_error)
  UsernameError.Reserved -> stringResource(Res.string.edit_profile_screen_username_reserved_error)
  UsernameError.Taken -> stringResource(Res.string.edit_profile_screen_username_taken_error)
  is UsernameError.ChangedTooRecently -> pluralStringResource(
    resource = Res.plurals.edit_profile_screen_username_wait_error,
    quantity = daysToWait,
    formatArgs = arrayOf(daysToWait),
  )
}

@PreviewLightDark
@Composable
private fun EditProfileScreenPreview() = OpenBetaTheme {
  Content(uiState = previewUiState(remember { previewForm() }))
}

@PreviewLightDark
@Composable
private fun UsernameErrorPreview() = OpenBetaTheme {
  Content(
    uiState = previewUiState(
      remember { previewForm().apply { rejectUsername(UsernameError.Taken) } },
    ),
  )
}

private fun previewForm() = EditProfileForm(
  savedName = "Madam Honda",
  savedUsername = "madamhonda",
  savedBio = "Always looking for the next splitter crack.",
)

private fun previewUiState(form: EditProfileForm) = EditProfileUiState(
  form = form,
  saving = false,
  showingDiscardDialog = false,
  onAction = {},
)
