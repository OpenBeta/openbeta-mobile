package io.openbeta.features.climb.edit

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.ui.unit.dp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import io.openbeta.data.climb.Climb
import io.openbeta.data.climb.Pitch
import io.openbeta.data.climb.Type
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
import io.openbeta.features.common.ChipGroup
import io.openbeta.features.common.DiscardChangesDialog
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
import openbeta.features.generated.resources.edit_climb_description_pitch_length_label
import openbeta.features.generated.resources.edit_climb_description_pitch_types_label
import openbeta.features.generated.resources.edit_climb_description_pitches_header
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.resources.stringResource

private const val MAX_NUMBER_LENGTH = 4

private val DigitsOnly = InputTransformation.maxLengthReject(MAX_NUMBER_LENGTH).byValue { current, proposed ->
  if (proposed.all { it in '0'..'9' }) proposed else current
}

@Composable
internal fun EditClimbDescriptionDialog(uiState: EditClimbDescriptionUiState) {
  NavigationBackHandler(
    state = rememberNavigationEventState(currentInfo = NavigationEventInfo.None),
    isBackEnabled = uiState.form?.hasChanges == true,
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
  val contentModifier = Modifier.fillMaxSize()
    .padding(padding)
    .consumeWindowInsets(padding)

  if (uiState.form == null) {
    Box(
      modifier = contentModifier,
      contentAlignment = Alignment.Center,
    ) {
      CircularProgressIndicator()
    }
  } else {
    Form(
      modifier = contentModifier.imePadding()
        .verticalScroll(rememberScrollState())
        .padding(vertical = 16.dp),
      form = uiState.form,
      uiState = uiState,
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
private fun Form(
  form: ClimbDescriptionForm,
  uiState: EditClimbDescriptionUiState,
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
private fun Pitches(
  form: ClimbDescriptionForm,
  uiState: EditClimbDescriptionUiState,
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
  uiState: EditClimbDescriptionUiState,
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
  uiState: EditClimbDescriptionUiState,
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
      LaunchedEffect(entered, transition.currentState) {
        if (entered && transition.currentState == EnterExitState.Visible) {
          withFrameNanos { }
          bringIntoViewRequester.bringIntoView()
        }
      }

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
  uiState: EditClimbDescriptionUiState,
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
    NumberField(
      modifier = Modifier.weight(1f),
      state = pitch.lengthState,
      label = stringResource(Res.string.edit_climb_description_pitch_length_label),
      enabled = !uiState.saving,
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
private fun GradeField(
  index: Int,
  pitch: PitchForm,
  uiState: EditClimbDescriptionUiState,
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
  uiState: EditClimbDescriptionUiState,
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
    selectedIndices = pitch.types.orEmpty().mapTo(mutableSetOf()) { pitch.availableTypes.indexOf(it) },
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
  uiState: EditClimbDescriptionUiState,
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
  uiState: EditClimbDescriptionUiState,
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
private fun NumberField(
  state: TextFieldState,
  label: String,
  enabled: Boolean,
  modifier: Modifier = Modifier,
) = OutlinedTextField(
  modifier = modifier,
  state = state,
  enabled = enabled,
  label = { Text(label) },
  inputTransformation = DigitsOnly,
  keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
  lineLimits = TextFieldLineLimits.SingleLine,
)

@PreviewLightDark
@Composable
private fun CollapsedPreview() = OpenBetaTheme {
  Content(uiState = previewUiState(remember { ClimbDescriptionForm(previewClimb()) }))
}

@PreviewLightDark
@Composable
private fun ExpandedPreview() = OpenBetaTheme {
  Content(uiState = previewUiState(remember { ClimbDescriptionForm(previewClimb()).apply { toggleExpanded(0) } }))
}

private fun previewUiState(form: ClimbDescriptionForm) = EditClimbDescriptionUiState(
  form = form,
  saving = false,
  showingDiscardDialog = false,
  onAction = {},
)

@Suppress("detekt:MagicNumber")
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
  pitches = listOf(
    Pitch(
      id = "1",
      pitchNumber = 1,
      description = "Climb the left-facing corner to a large ledge.",
      length = 30,
      boltCount = 4,
      grade = "5.9",
      types = listOf(Type.TRAD),
    ),
    Pitch(
      id = "2",
      pitchNumber = 2,
      description = "",
      length = 25,
      boltCount = null,
      grade = "5.10a",
      types = listOf(Type.TRAD),
    ),
  ),
)
