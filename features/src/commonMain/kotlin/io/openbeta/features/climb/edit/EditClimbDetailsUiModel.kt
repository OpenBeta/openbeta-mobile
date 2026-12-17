package io.openbeta.features.climb.edit

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.retain.retain
import androidx.compose.runtime.setValue
import io.openbeta.features.climb.edit.EditClimbDetailsUiAction.AddPitchClick
import io.openbeta.features.climb.edit.EditClimbDetailsUiAction.CancelClick
import io.openbeta.features.climb.edit.EditClimbDetailsUiAction.RemovePitchClick
import io.openbeta.features.climb.edit.EditClimbDetailsUiAction.SaveClick
import io.openbeta.ui.common.uimodel.UiModel
import io.openbeta.util.common.log.log

private const val MIN_PITCHES = 1
private const val MAX_PITCHES = 99

internal class EditClimbDetailsUiModel(
  private val navKey: EditClimbDetailsNavKey,
  private val navigator: EditClimbDetailsNavigator,
) : UiModel<EditClimbDetailsUiState> {

  @Composable
  override fun produceState(): EditClimbDetailsUiState {
    val heightState = retain { TextFieldState(navKey.height?.toString().orEmpty()) }
    var pitchCount by retain {
      mutableIntStateOf(
        navKey.pitchCount.coerceIn(
          minimumValue = MIN_PITCHES,
          maximumValue = MAX_PITCHES,
        ),
      )
    }

    return EditClimbDetailsUiState(
      heightState = heightState,
      pitchCount = pitchCount,
      showPitches = !navKey.isBoulder,
      canRemovePitch = pitchCount > MIN_PITCHES,
      canAddPitch = pitchCount < MAX_PITCHES,
      onAction = { action ->
        log.i { "Ui Action: $action" }

        when (action) {
          RemovePitchClick -> pitchCount = (pitchCount - 1).coerceAtLeast(MIN_PITCHES)
          AddPitchClick -> pitchCount = (pitchCount + 1).coerceAtMost(MAX_PITCHES)
          CancelClick -> navigator.goBack()
          SaveClick -> navigator.goBack()
        }
      },
    )
  }
}
