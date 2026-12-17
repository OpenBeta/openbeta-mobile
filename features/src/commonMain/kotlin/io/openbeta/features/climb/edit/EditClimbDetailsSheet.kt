package io.openbeta.features.climb.edit

import androidx.compose.foundation.layout.Arrangement.Absolute.spacedBy
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.maxLengthReject
import androidx.compose.foundation.text.input.then
import androidx.compose.material3.BottomSheetDefaults.DragHandle
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.openbeta.features.climb.edit.EditClimbDetailsUiAction.AddPitchClick
import io.openbeta.features.climb.edit.EditClimbDetailsUiAction.CancelClick
import io.openbeta.features.climb.edit.EditClimbDetailsUiAction.RemovePitchClick
import io.openbeta.features.climb.edit.EditClimbDetailsUiAction.SaveClick
import io.openbeta.features.common.icons.Icons
import io.openbeta.features.common.icons.filled.Add
import io.openbeta.features.common.icons.filled.Remove
import io.openbeta.ui.common.theme.OpenBetaTheme
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.common_cancel_button_label
import openbeta.features.generated.resources.common_save_button_label
import openbeta.features.generated.resources.edit_climb_details_sheet_add_pitch_label
import openbeta.features.generated.resources.edit_climb_details_sheet_height_label
import openbeta.features.generated.resources.edit_climb_details_sheet_height_suffix
import openbeta.features.generated.resources.edit_climb_details_sheet_pitches_label
import openbeta.features.generated.resources.edit_climb_details_sheet_remove_pitch_label
import openbeta.features.generated.resources.edit_climb_details_sheet_title
import org.jetbrains.compose.resources.stringResource

private const val MAX_HEIGHT_LENGTH = 4

private val DigitsOnly = InputTransformation {
  if (!asCharSequence().all { it.isDigit() }) revertAllChanges()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun EditClimbDetailsSheet(uiState: EditClimbDetailsUiState) = Column(
  modifier = Modifier
    .wrapContentSize()
    .padding(horizontal = 16.dp)
    .padding(bottom = 32.dp)
    .navigationBarsPadding(),
  verticalArrangement = spacedBy(16.dp),
) {
  DragHandle(
    modifier = Modifier.align(Alignment.CenterHorizontally),
  )

  Text(
    text = stringResource(Res.string.edit_climb_details_sheet_title),
    style = MaterialTheme.typography.titleLarge,
  )

  HeightField(
    modifier = Modifier.fillMaxWidth(),
    state = uiState.heightState,
  )

  if (uiState.showPitches) {
    PitchesStepper(
      modifier = Modifier.fillMaxWidth(),
      uiState = uiState,
    )
  }

  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(top = 8.dp),
    horizontalArrangement = spacedBy(16.dp),
  ) {
    OutlinedButton(
      modifier = Modifier.weight(.5f),
      onClick = { uiState.onAction(CancelClick) },
    ) {
      Text(
        text = stringResource(Res.string.common_cancel_button_label),
        color = MaterialTheme.colorScheme.primary,
      )
    }
    Button(
      modifier = Modifier.weight(.5f),
      onClick = { uiState.onAction(SaveClick) },
    ) {
      Text(
        text = stringResource(Res.string.common_save_button_label),
      )
    }
  }
}

@Composable
private fun HeightField(
  state: TextFieldState,
  modifier: Modifier = Modifier,
) = OutlinedTextField(
  modifier = modifier,
  state = state,
  label = { Text(stringResource(Res.string.edit_climb_details_sheet_height_label)) },
  suffix = { Text(stringResource(Res.string.edit_climb_details_sheet_height_suffix)) },
  inputTransformation = InputTransformation.maxLengthReject(MAX_HEIGHT_LENGTH).then(DigitsOnly),
  keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
  lineLimits = TextFieldLineLimits.SingleLine,
)

@Composable
private fun PitchesStepper(
  uiState: EditClimbDetailsUiState,
  modifier: Modifier = Modifier,
) = Row(
  modifier = modifier,
  verticalAlignment = Alignment.CenterVertically,
) {
  Text(
    modifier = Modifier.weight(1f),
    text = stringResource(Res.string.edit_climb_details_sheet_pitches_label),
    style = MaterialTheme.typography.bodyLarge,
  )

  FilledTonalIconButton(
    onClick = { uiState.onAction(RemovePitchClick) },
    enabled = uiState.canRemovePitch,
  ) {
    Icon(
      imageVector = Icons.Filled.Remove,
      contentDescription = stringResource(Res.string.edit_climb_details_sheet_remove_pitch_label),
    )
  }

  Text(
    modifier = Modifier.widthIn(min = 48.dp),
    text = uiState.pitchCount.toString(),
    style = MaterialTheme.typography.titleLarge,
    textAlign = TextAlign.Center,
  )

  FilledTonalIconButton(
    onClick = { uiState.onAction(AddPitchClick) },
    enabled = uiState.canAddPitch,
  ) {
    Icon(
      imageVector = Icons.Filled.Add,
      contentDescription = stringResource(Res.string.edit_climb_details_sheet_add_pitch_label),
    )
  }
}

@PreviewLightDark
@Composable
private fun EditClimbDetailsSheetPreview() = OpenBetaTheme {
  Surface {
    EditClimbDetailsSheet(
      uiState = EditClimbDetailsUiState(
        heightState = TextFieldState("180"),
        pitchCount = 5,
        showPitches = true,
        canRemovePitch = true,
        canAddPitch = true,
        onAction = {},
      ),
    )
  }
}

@PreviewLightDark
@Composable
private fun EditClimbDetailsSheetBoulderPreview() = OpenBetaTheme {
  Surface {
    EditClimbDetailsSheet(
      uiState = EditClimbDetailsUiState(
        heightState = TextFieldState("5"),
        pitchCount = 1,
        showPitches = false,
        canRemovePitch = false,
        canAddPitch = true,
        onAction = {},
      ),
    )
  }
}
