package io.openbeta.features.climb.edit

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement.Absolute.spacedBy
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.byValue
import androidx.compose.foundation.text.input.maxLengthReject
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import io.openbeta.data.climb.Climb
import io.openbeta.data.settings.LengthUnit
import io.openbeta.features.climb.ClimbPreviewParameterProvider
import io.openbeta.features.climb.PitchDescription
import io.openbeta.features.climb.PitchHeader
import io.openbeta.features.climb.edit.EditClimbDescriptionUiAction.AddPitchClick
import io.openbeta.features.climb.edit.EditClimbDescriptionUiAction.CloseClick
import io.openbeta.features.climb.edit.EditClimbDescriptionUiAction.DeletePitchClick
import io.openbeta.features.climb.edit.EditClimbDescriptionUiAction.DiscardConfirmClick
import io.openbeta.features.climb.edit.EditClimbDescriptionUiAction.DiscardDismissClick
import io.openbeta.features.climb.edit.EditClimbDescriptionUiAction.ExpandPitchClick
import io.openbeta.features.climb.edit.EditClimbDescriptionUiAction.PitchGradeChange
import io.openbeta.features.climb.edit.EditClimbDescriptionUiAction.PitchTypeClick
import io.openbeta.features.climb.edit.EditClimbDescriptionUiAction.SaveClick
import io.openbeta.features.climb.edit.EditClimbDescriptionUiAction.TabClick
import io.openbeta.features.climb.edit.EditClimbDescriptionUiState.Loaded
import io.openbeta.features.climb.edit.EditClimbDescriptionUiState.Loading
import io.openbeta.features.common.ChipGroup
import io.openbeta.features.common.DiscardChangesDialog
import io.openbeta.features.common.EditorTab
import io.openbeta.features.common.EditorTabRow
import io.openbeta.features.common.MarkdownView
import io.openbeta.features.common.MultiSelectChipGroup
import io.openbeta.features.common.icons.Icons
import io.openbeta.features.common.icons.filled.Add
import io.openbeta.features.common.icons.outlined.Close
import io.openbeta.ui.common.theme.OpenBetaTheme
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.climb_types
import openbeta.features.generated.resources.edit_climb_description_add_pitch_button_label
import openbeta.features.generated.resources.edit_climb_description_collapse_pitch_button_content_description
import openbeta.features.generated.resources.edit_climb_description_delete_pitch_button_content_description
import openbeta.features.generated.resources.edit_climb_description_description_label
import openbeta.features.generated.resources.edit_climb_description_dialog_title
import openbeta.features.generated.resources.edit_climb_description_expand_pitch_button_content_description
import openbeta.features.generated.resources.edit_climb_description_pitch_bolts_label
import openbeta.features.generated.resources.edit_climb_description_pitch_grade_label
import openbeta.features.generated.resources.edit_climb_description_pitch_length_feet_label
import openbeta.features.generated.resources.edit_climb_description_pitch_length_meters_label
import openbeta.features.generated.resources.edit_climb_description_pitch_types_label
import openbeta.features.generated.resources.edit_climb_description_pitches_header
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.resources.stringResource

private const val MAX_NUMBER_LENGTH = 4

private val DigitsOnly = InputTransformation.maxLengthReject(MAX_NUMBER_LENGTH).byValue { current, proposed ->
  if (proposed.all { it in '0'..'9' }) proposed else current
}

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
    Column {
      TopAppBar(
        onCloseClick = { uiState.onAction(CloseClick) },
        actions = {
          SaveButton(
            loading = uiState.saving,
            onClick = { uiState.onAction(SaveClick) },
          )
        },
      )
      EditorTabRow(
        selectedTab = uiState.selectedTab,
        onTabClick = { uiState.onAction(TabClick(it)) },
      )
    }
  },
) { padding ->
  val formScrollState = rememberScrollState()
  val contentModifier = Modifier.fillMaxSize()
    .padding(padding)
    .consumeWindowInsets(padding)

  when (uiState.selectedTab) {
    EditorTab.Edit -> Form(
      modifier = contentModifier
        .imePadding()
        .verticalScroll(formScrollState)
        .padding(vertical = 16.dp),
      form = uiState.form,
      uiState = uiState,
    )

    EditorTab.Preview -> FormPreview(
      modifier = contentModifier
        .verticalScroll(rememberScrollState())
        .padding(16.dp),
      form = uiState.form,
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
private fun Form(
  form: ClimbDescriptionForm,
  uiState: Loaded,
  modifier: Modifier = Modifier,
) = Column(
  modifier = modifier,
  verticalArrangement = spacedBy(16.dp),
) {
  DescriptionField(
    modifier = Modifier.padding(horizontal = 16.dp),
    state = form.descriptionState,
    enabled = !uiState.saving,
  )

  if (form.canEditPitches) {
    Text(
      modifier = Modifier.padding(horizontal = 16.dp),
      text = stringResource(Res.string.edit_climb_description_pitches_header),
      style = MaterialTheme.typography.titleLarge,
    )

    Pitches(
      modifier = Modifier.padding(horizontal = 16.dp),
      form = form,
      uiState = uiState,
    )
  }
}

@Composable
private fun FormPreview(
  form: ClimbDescriptionForm,
  modifier: Modifier = Modifier,
) = Column(
  modifier = modifier,
  verticalArrangement = spacedBy(16.dp),
) {
  if (form.description.isNotBlank()) {
    MarkdownView(form.description)
  }

  form.pitches.forEachIndexed { index, pitch ->
    PitchDescription(
      modifier = Modifier.fillMaxWidth(),
      pitch = pitch.toPitch(pitchNumber = index + 1),
      lengthUnit = form.lengthUnit,
    )
  }
}

@Composable
private fun Pitches(
  form: ClimbDescriptionForm,
  uiState: Loaded,
  modifier: Modifier = Modifier,
) = Column(modifier = modifier) {
  val initialPitches = remember(form) { form.pitches }
  var index = 0

  form.allPitches.forEach { pitch ->
    key(pitch) {
      AnimatedPitchCard(
        index = index,
        pitch = pitch,
        initiallyVisible = pitch in initialPitches,
        expanded = pitch == form.expandedPitch,
        uiState = uiState,
      )
    }
    if (!pitch.deleted) index++
  }

  AddPitchButton(uiState = uiState)
}

@Composable
private fun ColumnScope.AnimatedPitchCard(
  index: Int,
  pitch: PitchForm,
  initiallyVisible: Boolean,
  expanded: Boolean,
  uiState: Loaded,
) {
  val visibleState = remember { MutableTransitionState(initiallyVisible) }
  visibleState.targetState = !pitch.deleted

  AnimatedVisibility(
    visibleState = visibleState,
    enter = fadeIn() + expandVertically(expandFrom = Alignment.Top),
    exit = fadeOut() + shrinkVertically(shrinkTowards = Alignment.Top),
  ) {
    PitchCard(
      modifier = Modifier.padding(bottom = 8.dp),
      index = index,
      pitch = pitch,
      expanded = expanded,
      entered = transition.currentState == EnterExitState.Visible,
      // The index of a deleted pitch now belongs to the next one.
      uiState = if (pitch.deleted) uiState.copy(onAction = {}) else uiState,
    )
  }
}

@Composable
private fun PitchCard(
  index: Int,
  pitch: PitchForm,
  expanded: Boolean,
  entered: Boolean,
  uiState: Loaded,
  modifier: Modifier = Modifier,
) {
  val bringIntoViewRequester = remember { BringIntoViewRequester() }

  OutlinedCard(
    modifier = modifier.bringIntoViewRequester(bringIntoViewRequester),
  ) {
    Row(
      modifier = Modifier.padding(4.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      ExpandButton(
        expanded = expanded,
        onClick = { uiState.onAction(ExpandPitchClick(index)) },
      )
      PitchHeader(
        modifier = Modifier.weight(1f),
        pitchNumber = index + 1,
        grade = pitch.grade,
        length = pitch.length,
        lengthUnit = uiState.form.lengthUnit,
        boltCount = pitch.boltCount,
      )
      DeletePitchButton(
        index = index,
        uiState = uiState,
      )
    }

    AnimatedVisibility(
      visible = expanded,
      enter = fadeIn() + expandVertically(expandFrom = Alignment.Top),
      exit = fadeOut() + shrinkVertically(shrinkTowards = Alignment.Top),
    ) {
      BringIntoViewWhenExpanded(
        entered = entered,
        requester = bringIntoViewRequester,
      )

      PitchFields(
        modifier = Modifier.padding(
          start = 16.dp,
          end = 16.dp,
          bottom = 16.dp,
        ),
        index = index,
        pitch = pitch,
        uiState = uiState,
      )
    }
  }
}

@Composable
private fun AnimatedVisibilityScope.BringIntoViewWhenExpanded(
  entered: Boolean,
  requester: BringIntoViewRequester,
) {
  LaunchedEffect(entered, transition.currentState) {
    if (entered && transition.currentState == EnterExitState.Visible) {
      withFrameNanos { }
      requester.bringIntoView()
    }
  }
}

@Composable
private fun ExpandButton(
  expanded: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val rotation by animateFloatAsState(targetValue = if (expanded) 180f else 0f)
  val label = stringResource(
    if (expanded) {
      Res.string.edit_climb_description_collapse_pitch_button_content_description
    } else {
      Res.string.edit_climb_description_expand_pitch_button_content_description
    },
  )

  IconButton(
    modifier = modifier.semantics { contentDescription = label },
    onClick = onClick,
  ) {
    ExposedDropdownMenuDefaults.TrailingIcon(
      expanded = false,
      modifier = Modifier.rotate(rotation),
    )
  }
}

@Composable
private fun PitchFields(
  index: Int,
  pitch: PitchForm,
  uiState: Loaded,
  modifier: Modifier = Modifier,
) = Column(
  modifier = modifier,
  verticalArrangement = spacedBy(16.dp),
) {
  GradeField(
    index = index,
    pitch = pitch,
    uiState = uiState,
  )

  TypesField(
    index = index,
    pitch = pitch,
    uiState = uiState,
  )

  Row(horizontalArrangement = spacedBy(16.dp)) {
    LengthField(
      modifier = Modifier.weight(1f),
      pitch = pitch,
      uiState = uiState,
    )
    NumberField(
      modifier = Modifier.weight(1f),
      state = pitch.boltCountState,
      label = stringResource(Res.string.edit_climb_description_pitch_bolts_label),
      enabled = !uiState.saving,
    )
  }

  DescriptionField(
    state = pitch.descriptionState,
    enabled = !uiState.saving,
  )
}

@Composable
private fun LengthField(
  pitch: PitchForm,
  uiState: Loaded,
  modifier: Modifier = Modifier,
) {
  val label = when (uiState.form.lengthUnit) {
    LengthUnit.Metric -> Res.string.edit_climb_description_pitch_length_meters_label
    LengthUnit.Imperial -> Res.string.edit_climb_description_pitch_length_feet_label
  }

  NumberField(
    modifier = modifier,
    state = pitch.lengthState,
    label = stringResource(label),
    enabled = !uiState.saving,
  )
}

@Composable
private fun GradeField(
  index: Int,
  pitch: PitchForm,
  uiState: Loaded,
  modifier: Modifier = Modifier,
) = ChipGroup(
  modifier = modifier.fillMaxWidth(),
  label = {
    Text(
      text = stringResource(Res.string.edit_climb_description_pitch_grade_label),
      style = MaterialTheme.typography.labelLarge,
    )
  },
  enabled = !uiState.saving,
  options = pitch.grades,
  selectedIndex = pitch.grades.indexOf(pitch.grade).takeIf { it >= 0 },
  onSelectedIndexChange = { gradeIndex ->
    uiState.onAction(
      PitchGradeChange(
        index = index,
        grade = pitch.grades[gradeIndex],
      ),
    )
  },
)

@Composable
private fun TypesField(
  index: Int,
  pitch: PitchForm,
  uiState: Loaded,
  modifier: Modifier = Modifier,
) {
  val typeNames = stringArrayResource(Res.array.climb_types)

  MultiSelectChipGroup(
    modifier = modifier.fillMaxWidth(),
    label = {
      Text(
        text = stringResource(Res.string.edit_climb_description_pitch_types_label),
        style = MaterialTheme.typography.labelLarge,
      )
    },
    enabled = !uiState.saving,
    options = pitch.availableTypes.map { typeNames[it.ordinal] },
    selectedIndices = pitch.types.mapTo(mutableSetOf()) { pitch.availableTypes.indexOf(it) },
    onOptionClick = { typeIndex ->
      uiState.onAction(
        PitchTypeClick(
          index = index,
          type = pitch.availableTypes[typeIndex],
        ),
      )
    },
  )
}

@Composable
private fun DeletePitchButton(
  index: Int,
  uiState: Loaded,
  modifier: Modifier = Modifier,
) = IconButton(
  modifier = modifier,
  onClick = { uiState.onAction(DeletePitchClick(index)) },
  enabled = !uiState.saving,
) {
  Icon(
    imageVector = Icons.Outlined.Close,
    contentDescription = stringResource(Res.string.edit_climb_description_delete_pitch_button_content_description),
  )
}

@Composable
private fun AddPitchButton(
  uiState: Loaded,
  modifier: Modifier = Modifier,
) = TextButton(
  modifier = modifier,
  onClick = { uiState.onAction(AddPitchClick) },
  enabled = !uiState.saving,
  contentPadding = PaddingValues(horizontal = 16.dp),
) {
  Icon(
    modifier = Modifier.padding(end = 12.dp),
    imageVector = Icons.Filled.Add,
    contentDescription = null,
  )
  Text(stringResource(Res.string.edit_climb_description_add_pitch_button_label))
}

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

@Composable
internal fun NumberField(
  state: TextFieldState,
  label: String,
  enabled: Boolean,
  modifier: Modifier = Modifier,
  error: String? = null,
) = OutlinedTextField(
  modifier = modifier,
  state = state,
  enabled = enabled,
  label = { Text(label) },
  isError = error != null,
  supportingText = error?.let { { Text(it) } },
  inputTransformation = DigitsOnly,
  keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
  lineLimits = TextFieldLineLimits.SingleLine,
)

@PreviewLightDark
@Composable
private fun CollapsedPreview(
  @PreviewParameter(ClimbPreviewParameterProvider::class) climb: Climb,
) = OpenBetaTheme {
  val form = remember {
    ClimbDescriptionForm(
      climb = climb,
      lengthUnit = LengthUnit.Metric,
    )
  }

  Content(uiState = previewUiState(form))
}

@PreviewLightDark
@Composable
private fun ExpandedPreview(
  @PreviewParameter(ClimbPreviewParameterProvider::class) climb: Climb,
) = OpenBetaTheme {
  val form = remember {
    ClimbDescriptionForm(
      climb = climb,
      lengthUnit = LengthUnit.Imperial,
    ).apply { toggleExpanded(0) }
  }

  Content(uiState = previewUiState(form))
}

@PreviewLightDark
@Composable
private fun PreviewTabPreview(
  @PreviewParameter(ClimbPreviewParameterProvider::class) climb: Climb,
) = OpenBetaTheme {
  val form = remember {
    ClimbDescriptionForm(
      climb = climb,
      lengthUnit = LengthUnit.Metric,
    )
  }

  Content(uiState = previewUiState(form).copy(selectedTab = EditorTab.Preview))
}

private fun previewUiState(form: ClimbDescriptionForm) = Loaded(
  form = form,
  selectedTab = EditorTab.Edit,
  saving = false,
  showingDiscardDialog = false,
  onAction = {},
)
