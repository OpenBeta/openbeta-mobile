package io.openbeta.features.tick

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import io.openbeta.data.grade.YdsGrade
import io.openbeta.data.tick.AttemptType
import io.openbeta.data.tick.RopedAttemptTypes
import io.openbeta.data.tick.TickStyle
import io.openbeta.features.common.ChipGroup
import io.openbeta.features.common.DatePickerDialog
import io.openbeta.features.common.DiscardChangesDialog
import io.openbeta.features.common.MenuTextField
import io.openbeta.features.common.icons.Icons
import io.openbeta.features.common.icons.outlined.Close
import io.openbeta.features.tick.TickUiAction.AttemptTypeChange
import io.openbeta.features.tick.TickUiAction.CloseClick
import io.openbeta.features.tick.TickUiAction.DateClick
import io.openbeta.features.tick.TickUiAction.DatePickerDismiss
import io.openbeta.features.tick.TickUiAction.DateSelected
import io.openbeta.features.tick.TickUiAction.DiscardConfirmClick
import io.openbeta.features.tick.TickUiAction.DiscardDismissClick
import io.openbeta.features.tick.TickUiAction.GradeChange
import io.openbeta.features.tick.TickUiAction.NotesChange
import io.openbeta.features.tick.TickUiAction.SaveClick
import io.openbeta.features.tick.TickUiAction.StyleChange
import io.openbeta.ui.common.theme.OpenBetaTheme
import io.openbeta.util.common.date.monthDayYearFormat
import io.openbeta.util.common.date.toLocalDate
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.common_save_button_label
import openbeta.features.generated.resources.tick_dialog_attempt_type_label
import openbeta.features.generated.resources.tick_dialog_date_label
import openbeta.features.generated.resources.tick_dialog_grade_label
import openbeta.features.generated.resources.tick_dialog_notes_label
import openbeta.features.generated.resources.tick_dialog_style_label
import openbeta.features.generated.resources.tick_dialog_title
import openbeta.features.generated.resources.tick_dialog_title_editing
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun TickDialog(uiState: TickUiState) {
  NavigationBackHandler(
    state = rememberNavigationEventState(currentInfo = NavigationEventInfo.None),
    isBackEnabled = uiState.hasChanges,
    onBackCompleted = { uiState.onAction(CloseClick) },
  )

  Scaffold(
    modifier = Modifier.fillMaxSize(),
    topBar = { TopAppBar(uiState = uiState) },
  ) { padding ->
    Column(
      modifier = Modifier.fillMaxSize()
        .padding(padding)
        .consumeWindowInsets(padding)
        .imePadding()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 16.dp),
    ) {
      DateField(uiState = uiState)

      GradeField(
        modifier = Modifier.padding(top = 16.dp),
        uiState = uiState,
      )

      AnimatedVisibility(
        visible = uiState.styleVisible,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically(),
      ) {
        StyleField(
          modifier = Modifier.padding(top = 16.dp),
          uiState = uiState,
        )
      }

      AnimatedVisibility(
        visible = uiState.attemptTypeVisible,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically(),
      ) {
        AttemptTypeField(
          modifier = Modifier.padding(top = 16.dp),
          uiState = uiState,
        )
      }

      NotesField(
        modifier = Modifier.padding(top = 16.dp),
        uiState = uiState,
      )
    }
  }

  if (uiState.showingDatePicker) {
    DatePickerDialog(
      initialSelectedDate = uiState.date,
      onDateSelected = { date -> uiState.onAction(DateSelected(date)) },
      onDismiss = { uiState.onAction(DatePickerDismiss) },
    )
  }

  if (uiState.showingDiscardDialog) {
    DiscardChangesDialog(
      onConfirm = { uiState.onAction(DiscardConfirmClick) },
      onDismiss = { uiState.onAction(DiscardDismissClick) },
    )
  }
}

@Composable
private fun TopAppBar(uiState: TickUiState) = TopAppBar(
  title = {
    Text(stringResource(if (uiState.editing) Res.string.tick_dialog_title_editing else Res.string.tick_dialog_title))
  },
  navigationIcon = { CloseButton(onClick = { uiState.onAction(CloseClick) }) },
  actions = { SaveButton(uiState = uiState) },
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
private fun SaveButton(uiState: TickUiState) {
  val keyboardController = LocalSoftwareKeyboardController.current
  TextButton(
    onClick = {
      keyboardController?.hide()
      uiState.onAction(SaveClick)
    },
    enabled = !uiState.loading,
  ) {
    if (uiState.loading) {
      CircularProgressIndicator(
        strokeWidth = 2.dp,
        modifier = Modifier.size(ButtonDefaults.IconSize),
      )
    } else {
      Text(stringResource(Res.string.common_save_button_label))
    }
  }
}

@Composable
private fun DateField(uiState: TickUiState) {
  val focusManager = LocalFocusManager.current
  OutlinedTextField(
    modifier = Modifier.fillMaxWidth()
      .onFocusChanged { focusState ->
        if (!focusState.isFocused) return@onFocusChanged

        uiState.onAction(DateClick)
        focusManager.clearFocus()
      },
    enabled = !uiState.loading,
    label = { Text(stringResource(Res.string.tick_dialog_date_label)) },
    value = uiState.date.toLocalDate().monthDayYearFormat(),
    singleLine = true,
    onValueChange = { },
  )
}

@Composable
private fun GradeField(
  uiState: TickUiState,
  modifier: Modifier = Modifier,
) {
  ChipGroup(
    modifier = modifier.fillMaxWidth(),
    label = {
      Text(
        text = stringResource(Res.string.tick_dialog_grade_label),
        style = MaterialTheme.typography.labelLarge,
      )
    },
    enabled = !uiState.loading,
    options = uiState.grades,
    selectedIndex = uiState.grades.indexOf(uiState.selectedGrade).takeIf { it >= 0 },
    onSelectedIndexChange = { uiState.onAction(GradeChange(uiState.grades[it])) },
  )
}

@Composable
private fun StyleField(
  uiState: TickUiState,
  modifier: Modifier = Modifier,
) {
  val styles = (TickStyle.entries - TickStyle.Boulder).toList()
  MenuTextField(
    modifier = modifier.fillMaxWidth(),
    label = { Text(stringResource(Res.string.tick_dialog_style_label)) },
    enabled = !uiState.loading,
    options = styles.map { stringResource(it.displayName) },
    selectedIndex = uiState.selectedStyle?.let { styles.indexOf(it) },
    onSelectedIndexChange = { uiState.onAction(StyleChange(styles[it])) },
  )
}

@Composable
private fun AttemptTypeField(
  uiState: TickUiState,
  modifier: Modifier = Modifier,
) {
  MenuTextField(
    modifier = modifier.fillMaxWidth(),
    label = { Text(stringResource(Res.string.tick_dialog_attempt_type_label)) },
    enabled = !uiState.loading,
    options = uiState.attemptTypes.map { stringResource(it.displayName) },
    selectedIndex = uiState.attemptType?.let { uiState.attemptTypes.indexOf(it) },
    onSelectedIndexChange = { uiState.onAction(AttemptTypeChange(uiState.attemptTypes[it])) },
  )
}

@Composable
private fun NotesField(
  uiState: TickUiState,
  modifier: Modifier = Modifier,
) {
  OutlinedTextField(
    modifier = modifier.fillMaxWidth()
      .height(250.dp),
    enabled = !uiState.loading,
    value = uiState.notes,
    onValueChange = { uiState.onAction(NotesChange(it)) },
    label = { Text(stringResource(Res.string.tick_dialog_notes_label)) },
  )
}

@PreviewLightDark
@Composable
private fun TickDialogEmptyPreview() = OpenBetaTheme {
  Surface(modifier = Modifier.fillMaxSize()) {
    TickDialog(
      uiState = TickUiState(
        editing = false,
        date = 0L,
        grades = YdsGrade.entries.map { it.displayName },
        attemptTypeVisible = true,
        attemptTypes = RopedAttemptTypes.toList(),
        onAction = {},
      ),
    )
  }
}

@PreviewLightDark
@Composable
private fun TickDialogPreview() = OpenBetaTheme {
  Surface(modifier = Modifier.fillMaxSize()) {
    TickDialog(
      uiState = TickUiState(
        editing = false,
        date = 0L,
        grades = YdsGrade.entries.map { it.displayName },
        selectedGrade = YdsGrade.FIVE_TEN_A.displayName,
        selectedStyle = TickStyle.Lead,
        styleVisible = true,
        attemptTypeVisible = true,
        attemptTypes = RopedAttemptTypes.toList(),
        attemptType = AttemptType.FellHung,
        notes = "Redpoint attempt, fell at the third bolt.",
        onAction = {},
      ),
    )
  }
}

@PreviewLightDark
@Composable
private fun TickDialogLoadingPreview() = OpenBetaTheme {
  Surface(modifier = Modifier.fillMaxSize()) {
    TickDialog(
      uiState = TickUiState(
        editing = false,
        date = 0L,
        grades = YdsGrade.entries.map { it.displayName },
        attemptTypes = RopedAttemptTypes.toList(),
        selectedStyle = TickStyle.Lead,
        styleVisible = true,
        attemptTypeVisible = true,
        attemptType = AttemptType.FellHung,
        notes = "Redpoint attempt, fell at the third bolt.",
        loading = true,
        onAction = {},
      ),
    )
  }
}
