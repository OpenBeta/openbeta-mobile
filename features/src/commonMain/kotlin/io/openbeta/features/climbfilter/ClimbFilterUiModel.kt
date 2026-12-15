package io.openbeta.features.climbfilter

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.retain.retain
import androidx.compose.runtime.setValue
import com.github.michaelbull.result.onErr
import com.github.michaelbull.result.onOk
import io.openbeta.data.climbfilter.ClimbFilter
import io.openbeta.data.climbfilter.ClimbFilterRepository
import io.openbeta.features.climbfilter.ClimbFilterUiAction.ApplyClick
import io.openbeta.features.climbfilter.ClimbFilterUiAction.CancelClick
import io.openbeta.features.climbfilter.ClimbFilterUiAction.ClearClick
import io.openbeta.features.climbfilter.ClimbFilterUiAction.MaxBoulderGradeSelect
import io.openbeta.features.climbfilter.ClimbFilterUiAction.MaxRopeGradeSelect
import io.openbeta.features.climbfilter.ClimbFilterUiAction.MinBoulderGradeSelect
import io.openbeta.features.climbfilter.ClimbFilterUiAction.MinRopeGradeSelect
import io.openbeta.features.climbfilter.ClimbFilterUiAction.PitchSelect
import io.openbeta.features.climbfilter.ClimbFilterUiAction.TypeSelect
import io.openbeta.notification.snackbar.SnackbarManager
import io.openbeta.ui.common.uimodel.UiModel
import io.openbeta.ui.common.uimodel.retainCoroutineScope
import io.openbeta.util.common.log.log
import kotlinx.coroutines.launch
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.climb_filter_sheet_apply_error_message
import org.jetbrains.compose.resources.getString

internal class ClimbFilterUiModel(
  private val navKey: ClimbFilterNavKey,
  private val navigator: ClimbFilterNavigator,
  private val climbFilterRepository: ClimbFilterRepository,
  private val snackbarManager: SnackbarManager,
) : UiModel<ClimbFilterUiState> {

  @Composable
  override fun produceState(): ClimbFilterUiState {
    val scope = retainCoroutineScope()
    var climbFilter by retain { mutableStateOf(climbFilterRepository.climbFilter.value) }

    return ClimbFilterUiState(
      climbFilter = climbFilter,
      isBoulderingArea = navKey.isBoulderingArea,
      onAction = { action ->
        log.i { "Ui Action: $action" }

        scope.launch {
          when (action) {
            ApplyClick -> saveClimbFilter(climbFilter)
            is TypeSelect -> climbFilter = climbFilter.copy(type = ClimbFilter.Type.entries[action.index])
            is PitchSelect -> climbFilter = climbFilter.copy(pitches = ClimbFilter.Pitch.entries[action.index])
            is MinRopeGradeSelect -> climbFilter = climbFilter.copy(minRopeGrade = action.minRopeGrade)
            is MaxRopeGradeSelect -> climbFilter = climbFilter.copy(maxRopeGrade = action.maxRopeGrade)
            is MinBoulderGradeSelect -> climbFilter = climbFilter.copy(minBoulderGrade = action.minBoulderGrade)
            is MaxBoulderGradeSelect -> climbFilter = climbFilter.copy(maxBoulderGrade = action.maxBoulderGrade)
            ClearClick -> climbFilter = ClimbFilter()
            CancelClick -> navigator.goBack()
          }
        }
      },
    )
  }

  private suspend fun saveClimbFilter(climbFilter: ClimbFilter) {
    climbFilterRepository.saveClimbFilter(climbFilter)
      .onOk { navigator.goBack() }
      .onErr { showSaveClimbFilterErrorSnackbar() }
  }

  private suspend fun showSaveClimbFilterErrorSnackbar() {
    snackbarManager.showSnackbar(getString(Res.string.climb_filter_sheet_apply_error_message))
  }
}
