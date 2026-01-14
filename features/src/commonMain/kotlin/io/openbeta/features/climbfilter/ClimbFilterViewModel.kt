package io.openbeta.features.climbfilter

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.openbeta.data.climbfilter.ClimbFilter
import io.openbeta.data.climbfilter.ClimbFilterRepository
import io.openbeta.data.grade.VScaleGrade
import io.openbeta.data.grade.YdsGrade
import io.openbeta.navigation.Navigator
import io.openbeta.notification.snackbar.SnackbarManager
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
) : ViewModel(), ClimbFilterSheetActionHandler {

  private val currentClimbFilter: ClimbFilter
    get() = climbFilterRepository.climbFilter.value

  private val _viewState = MutableStateFlow<ClimbFilterViewState>(
    ClimbFilterViewState(
      climbFilter = currentClimbFilter,
    ),
  )

  val viewState = _viewState.asStateFlow()

  override fun onApplyClick() {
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

  override fun onTypeSelect(index: Int) = _viewState.update {
    it.copy(
      climbFilter = it.climbFilter.copy(
        type = ClimbFilter.Type.entries[index],
      ),
    )
  }

  override fun onPitchSelect(index: Int) = _viewState.update {
    it.copy(
      climbFilter = it.climbFilter.copy(
        pitches = ClimbFilter.Pitch.entries[index],
      ),
    )
  }

  override fun onMinRopeGradeSelect(minRopeGrade: YdsGrade) = _viewState.update {
    it.copy(
      climbFilter = it.climbFilter.copy(
        minRopeGrade = minRopeGrade,
      ),
    )
  }

  override fun onMaxRopeGradeSelect(maxRopeGrade: YdsGrade) = _viewState.update {
    it.copy(
      climbFilter = it.climbFilter.copy(
        maxRopeGrade = maxRopeGrade,
      ),
    )
  }

  override fun onMinBoulderGradeSelect(minBoulderGrade: VScaleGrade) = _viewState.update {
    it.copy(
      climbFilter = it.climbFilter.copy(
        minBoulderGrade = minBoulderGrade,
      ),
    )
  }

  override fun onMaxBoulderGradeSelect(maxBoulderGrade: VScaleGrade) = _viewState.update {
    it.copy(
      climbFilter = it.climbFilter.copy(
        maxBoulderGrade = maxBoulderGrade,
      ),
    )
  }

  override fun onClearClick() = _viewState.update {
    it.copy(climbFilter = ClimbFilter())
  }

  override fun onCancelClick() {
    viewModelScope.launch { navigator.popBackStack() }
  }
}
