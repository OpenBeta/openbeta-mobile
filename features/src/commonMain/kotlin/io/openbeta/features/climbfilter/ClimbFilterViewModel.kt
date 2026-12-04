package io.openbeta.features.climbfilter

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.openbeta.data.climbfilter.ClimbFilter
import io.openbeta.data.climbfilter.ClimbFilterRepository
import io.openbeta.data.grade.VScaleGrade
import io.openbeta.data.grade.YdsGrade
import io.openbeta.features.climbfilter.ClimbFilterUiAction.ApplyClick
import io.openbeta.features.climbfilter.ClimbFilterUiAction.CancelClick
import io.openbeta.features.climbfilter.ClimbFilterUiAction.ClearClick
import io.openbeta.features.climbfilter.ClimbFilterUiAction.MaxBoulderGradeSelect
import io.openbeta.features.climbfilter.ClimbFilterUiAction.MaxRopeGradeSelect
import io.openbeta.features.climbfilter.ClimbFilterUiAction.MinBoulderGradeSelect
import io.openbeta.features.climbfilter.ClimbFilterUiAction.MinRopeGradeSelect
import io.openbeta.features.climbfilter.ClimbFilterUiAction.PitchSelect
import io.openbeta.features.climbfilter.ClimbFilterUiAction.TypeSelect
import io.openbeta.navigation.Navigator
import io.openbeta.notification.snackbar.SnackbarManager
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.onFailure
import io.openbeta.util.common.result.onSuccess
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.climb_filter_sheet_apply_error_message
import org.jetbrains.compose.resources.getString

internal class ClimbFilterViewModel(
  private val climbFilterRepository: ClimbFilterRepository,
  private val navigator: Navigator,
  private val snackbarManager: SnackbarManager,
) : ViewModel() {

  private val currentClimbFilter: ClimbFilter
    get() = climbFilterRepository.climbFilter.value

  private val _viewState = MutableStateFlow<ClimbFilterViewState>(
    ClimbFilterViewState(
      climbFilter = currentClimbFilter,
    ),
  )

  val viewState = _viewState.asStateFlow()

  fun onUiAction(action: ClimbFilterUiAction) {
    log.i { "Ui Action: $action" }
    when (action) {
      ApplyClick -> onApplyClick()
      is TypeSelect -> onTypeSelect(action.index)
      is PitchSelect -> onPitchSelect(action.index)
      is MinRopeGradeSelect -> onMinRopeGradeSelect(action.minRopeGrade)
      is MaxRopeGradeSelect -> onMaxRopeGradeSelect(action.maxRopeGrade)
      is MinBoulderGradeSelect -> onMinBoulderGradeSelect(action.minBoulderGrade)
      is MaxBoulderGradeSelect -> onMaxBoulderGradeSelect(action.maxBoulderGrade)
      ClearClick -> onClearClick()
      CancelClick -> onCancelClick()
    }
  }

  private fun onApplyClick() {
    viewModelScope.launch { saveClimbFilter() }
  }

  private suspend fun saveClimbFilter() {
    climbFilterRepository.saveClimbFilter(_viewState.value.climbFilter)
      .onSuccess { onSaveClimbFilterSuccess() }
      .onFailure { onSaveClimbFilterFailure() }
  }

  private suspend fun onSaveClimbFilterSuccess() = navigator.popBackStack()

  private suspend fun onSaveClimbFilterFailure() = snackbarManager.showSnackbar(
    getString(Res.string.climb_filter_sheet_apply_error_message),
  )

  private fun onTypeSelect(index: Int) = _viewState.update { state ->
    state.copy(
      climbFilter = state.climbFilter.copy(
        type = ClimbFilter.Type.entries[index],
      ),
    )
  }

  private fun onPitchSelect(index: Int) = _viewState.update { state ->
    state.copy(
      climbFilter = state.climbFilter.copy(
        pitches = ClimbFilter.Pitch.entries[index],
      ),
    )
  }

  private fun onMinRopeGradeSelect(minRopeGrade: YdsGrade) = _viewState.update { state ->
    state.copy(
      climbFilter = state.climbFilter.copy(
        minRopeGrade = minRopeGrade,
      ),
    )
  }

  private fun onMaxRopeGradeSelect(maxRopeGrade: YdsGrade) = _viewState.update { state ->
    state.copy(
      climbFilter = state.climbFilter.copy(
        maxRopeGrade = maxRopeGrade,
      ),
    )
  }

  private fun onMinBoulderGradeSelect(minBoulderGrade: VScaleGrade) = _viewState.update { state ->
    state.copy(
      climbFilter = state.climbFilter.copy(
        minBoulderGrade = minBoulderGrade,
      ),
    )
  }

  private fun onMaxBoulderGradeSelect(maxBoulderGrade: VScaleGrade) = _viewState.update { state ->
    state.copy(
      climbFilter = state.climbFilter.copy(
        maxBoulderGrade = maxBoulderGrade,
      ),
    )
  }

  private fun onClearClick() = _viewState.update {
    it.copy(climbFilter = ClimbFilter())
  }

  private fun onCancelClick() {
    viewModelScope.launch { navigator.popBackStack() }
  }
}
