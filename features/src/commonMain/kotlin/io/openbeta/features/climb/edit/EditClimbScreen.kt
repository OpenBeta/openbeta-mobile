package io.openbeta.features.climb.edit

import androidx.compose.foundation.layout.Arrangement.Absolute.spacedBy
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import io.openbeta.data.climb.Climb
import io.openbeta.data.settings.LengthUnit
import io.openbeta.features.climb.ClimbPreviewParameterProvider
import io.openbeta.features.climb.edit.EditClimbUiAction.CloseClick
import io.openbeta.features.climb.edit.EditClimbUiAction.DiscardConfirmClick
import io.openbeta.features.climb.edit.EditClimbUiAction.DiscardDismissClick
import io.openbeta.features.climb.edit.EditClimbUiAction.GradeChange
import io.openbeta.features.climb.edit.EditClimbUiAction.SaveClick
import io.openbeta.features.climb.edit.EditClimbUiAction.TypeClick
import io.openbeta.features.climb.edit.EditClimbUiState.Loaded
import io.openbeta.features.climb.edit.EditClimbUiState.Loading
import io.openbeta.features.common.ChipGroup
import io.openbeta.features.common.DiscardChangesDialog
import io.openbeta.features.common.MultiSelectChipGroup
import io.openbeta.ui.common.theme.OpenBetaTheme
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.climb_types
import openbeta.features.generated.resources.edit_climb_screen_bolts_error
import openbeta.features.generated.resources.edit_climb_screen_bolts_label
import openbeta.features.generated.resources.edit_climb_screen_grade_error
import openbeta.features.generated.resources.edit_climb_screen_grade_label
import openbeta.features.generated.resources.edit_climb_screen_length_error
import openbeta.features.generated.resources.edit_climb_screen_length_feet_label
import openbeta.features.generated.resources.edit_climb_screen_length_meters_label
import openbeta.features.generated.resources.edit_climb_screen_name_error
import openbeta.features.generated.resources.edit_climb_screen_name_label
import openbeta.features.generated.resources.edit_climb_screen_title
import openbeta.features.generated.resources.edit_climb_screen_types_error
import openbeta.features.generated.resources.edit_climb_screen_types_label
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun EditClimbScreen(uiState: EditClimbUiState) = when (uiState) {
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
  Form(
    modifier = Modifier.fillMaxSize()
      .padding(padding)
      .consumeWindowInsets(padding)
      .imePadding()
      .verticalScroll(rememberScrollState())
      .padding(16.dp),
    uiState = uiState,
  )
}

@Composable
private fun TopAppBar(
  onCloseClick: () -> Unit,
  actions: @Composable RowScope.() -> Unit = {},
) = TopAppBar(
  title = { Text(stringResource(Res.string.edit_climb_screen_title)) },
  navigationIcon = { CloseButton(onClick = onCloseClick) },
  actions = actions,
)

@Composable
private fun Form(
  uiState: Loaded,
  modifier: Modifier = Modifier,
) = Column(
  modifier = modifier,
  verticalArrangement = spacedBy(16.dp),
) {
  NameField(uiState = uiState)
  TypesField(uiState = uiState)
  // The grade scales differ, so the scroll position of one is meaningless in the other.
  key(uiState.form.isBoulder) {
    GradeField(uiState = uiState)
  }
  Row(horizontalArrangement = spacedBy(16.dp)) {
    LengthField(
      modifier = Modifier.weight(1f),
      uiState = uiState,
    )
    BoltsField(
      modifier = Modifier.weight(1f),
      uiState = uiState,
    )
  }
}

@Composable
private fun NameField(
  uiState: Loaded,
  modifier: Modifier = Modifier,
) {
  val showError = uiState.showingErrors && !uiState.form.isNameValid

  OutlinedTextField(
    modifier = modifier.fillMaxWidth(),
    state = uiState.form.nameState,
    enabled = !uiState.saving,
    label = { Text(stringResource(Res.string.edit_climb_screen_name_label)) },
    isError = showError,
    supportingText = if (showError) {
      { Text(stringResource(Res.string.edit_climb_screen_name_error)) }
    } else {
      null
    },
    lineLimits = TextFieldLineLimits.SingleLine,
  )
}

@Composable
private fun TypesField(
  uiState: Loaded,
  modifier: Modifier = Modifier,
) = Column(modifier = modifier) {
  val form = uiState.form
  val typeNames = stringArrayResource(Res.array.climb_types)

  MultiSelectChipGroup(
    modifier = Modifier.fillMaxWidth(),
    label = {
      Text(
        text = stringResource(Res.string.edit_climb_screen_types_label),
        style = MaterialTheme.typography.labelLarge,
      )
    },
    enabled = !uiState.saving,
    options = form.availableTypes.map { typeNames[it.ordinal] },
    selectedIndices = form.types.mapTo(mutableSetOf()) { form.availableTypes.indexOf(it) },
    onOptionClick = { uiState.onAction(TypeClick(form.availableTypes[it])) },
  )

  if (uiState.showingErrors && !form.areTypesValid) {
    ErrorText(stringResource(Res.string.edit_climb_screen_types_error))
  }
}

@Composable
private fun GradeField(
  uiState: Loaded,
  modifier: Modifier = Modifier,
) = Column(modifier = modifier) {
  val form = uiState.form
  val grades = form.grades

  ChipGroup(
    modifier = Modifier.fillMaxWidth(),
    label = {
      Text(
        text = stringResource(Res.string.edit_climb_screen_grade_label),
        style = MaterialTheme.typography.labelLarge,
      )
    },
    enabled = !uiState.saving,
    options = grades,
    selectedIndex = grades.indexOf(form.grade).takeIf { it >= 0 },
    onSelectedIndexChange = { uiState.onAction(GradeChange(grades[it])) },
  )

  if (uiState.showingErrors && !form.isGradeValid) {
    ErrorText(stringResource(Res.string.edit_climb_screen_grade_error))
  }
}

@Composable
private fun LengthField(
  uiState: Loaded,
  modifier: Modifier = Modifier,
) {
  val showError = uiState.showingErrors && !uiState.form.isLengthValid
  val label = when (uiState.form.lengthUnit) {
    LengthUnit.Metric -> Res.string.edit_climb_screen_length_meters_label
    LengthUnit.Imperial -> Res.string.edit_climb_screen_length_feet_label
  }

  NumberField(
    modifier = modifier,
    state = uiState.form.lengthState,
    label = stringResource(label),
    enabled = !uiState.saving,
    error = if (showError) stringResource(Res.string.edit_climb_screen_length_error) else null,
  )
}

@Composable
private fun BoltsField(
  uiState: Loaded,
  modifier: Modifier = Modifier,
) {
  val showError = uiState.showingErrors && !uiState.form.isBoltCountValid

  NumberField(
    modifier = modifier,
    state = uiState.form.boltCountState,
    label = stringResource(Res.string.edit_climb_screen_bolts_label),
    enabled = !uiState.saving,
    error = if (showError) stringResource(Res.string.edit_climb_screen_bolts_error) else null,
  )
}

@Composable
private fun ErrorText(text: String) = Text(
  text = text,
  style = MaterialTheme.typography.bodySmall,
  color = MaterialTheme.colorScheme.error,
)

@PreviewLightDark
@Composable
private fun EditClimbScreenPreview(
  @PreviewParameter(ClimbPreviewParameterProvider::class) climb: Climb,
) = OpenBetaTheme {
  val form = remember {
    ClimbForm(
      climb = climb,
      lengthUnit = LengthUnit.Imperial,
    )
  }

  Content(uiState = previewUiState(form))
}

@PreviewLightDark
@Composable
private fun ErrorsPreview(
  @PreviewParameter(ClimbPreviewParameterProvider::class) climb: Climb,
) = OpenBetaTheme {
  val form = remember {
    ClimbForm(
      climb = climb.copy(name = "", types = emptyList(), boltCount = 8),
      lengthUnit = LengthUnit.Imperial,
    ).apply {
      lengthState.clearText()
      boltCountState.clearText()
    }
  }

  Content(uiState = previewUiState(form).copy(showingErrors = true))
}

private fun previewUiState(form: ClimbForm) = Loaded(
  form = form,
  saving = false,
  showingErrors = false,
  showingDiscardDialog = false,
  onAction = {},
)
