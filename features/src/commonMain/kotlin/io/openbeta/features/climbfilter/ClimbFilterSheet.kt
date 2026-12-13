package io.openbeta.features.climbfilter

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Arrangement.Absolute.spacedBy
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.BottomSheetDefaults.DragHandle
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberRangeSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.openbeta.data.climbfilter.ClimbFilter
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
import io.openbeta.features.common.MenuTextField
import io.openbeta.navigation.BottomSheet
import io.openbeta.ui.common.theme.OpenBetaTheme
import kotlinx.serialization.Serializable
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.climb_filter_pitches
import openbeta.features.generated.resources.climb_filter_sheet_apply_button_label
import openbeta.features.generated.resources.climb_filter_sheet_boulders_title
import openbeta.features.generated.resources.climb_filter_sheet_cancel_button_label
import openbeta.features.generated.resources.climb_filter_sheet_clear_button_label
import openbeta.features.generated.resources.climb_filter_sheet_climbs_title
import openbeta.features.generated.resources.climb_filter_sheet_grade_label
import openbeta.features.generated.resources.climb_filter_sheet_pitch_label
import openbeta.features.generated.resources.climb_filter_sheet_type_label
import openbeta.features.generated.resources.climb_filter_types
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import kotlin.math.roundToInt

@Serializable
data class ClimbFilterSheet(
  private val isBoulderingArea: Boolean,
) : BottomSheet {

  @Composable
  override fun Content() {
    val viewModel = koinViewModel<ClimbFilterViewModel>()
    val viewState by viewModel.viewState.collectAsStateWithLifecycle()

    ClimbFilterSheetContent(
      climbFilter = viewState.climbFilter,
      isBoulderingArea = isBoulderingArea,
      onUiAction = viewModel::onUiAction,
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ClimbFilterSheetContent(
  climbFilter: ClimbFilter,
  isBoulderingArea: Boolean,
  onUiAction: (ClimbFilterUiAction) -> Unit,
) = Column(
  modifier = Modifier
    .wrapContentSize()
    .padding(horizontal = 16.dp)
    .padding(bottom = 32.dp)
    .navigationBarsPadding(),
) {
  DragHandle(
    modifier = Modifier.align(Alignment.CenterHorizontally),
  )

  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = if (isBoulderingArea) {
        stringResource(Res.string.climb_filter_sheet_boulders_title)
      } else {
        stringResource(Res.string.climb_filter_sheet_climbs_title)
      },
      style = MaterialTheme.typography.titleLarge,
    )

    TextButton(
      onClick = { onUiAction(ClearClick) },
    ) {
      Text(
        text = stringResource(Res.string.climb_filter_sheet_clear_button_label),
      )
    }
  }

  if (!isBoulderingArea) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = spacedBy(16.dp),
    ) {
      MenuTextField(
        modifier = Modifier.weight(0.65f),
        label = { Text(stringResource(Res.string.climb_filter_sheet_type_label)) },
        options = stringArrayResource(Res.array.climb_filter_types),
        selectedIndex = climbFilter.type.ordinal,
        onSelectedIndexChange = { onUiAction(TypeSelect(it)) },
      )

      MenuTextField(
        modifier = Modifier.weight(0.35f),
        label = { Text(stringResource(Res.string.climb_filter_sheet_pitch_label)) },
        options = stringArrayResource(Res.array.climb_filter_pitches),
        selectedIndex = climbFilter.pitches.ordinal,
        onSelectedIndexChange = { onUiAction(PitchSelect(it)) },
      )
    }
  }

  Text(
    modifier = Modifier.padding(top = 16.dp),
    text = stringResource(Res.string.climb_filter_sheet_grade_label),
    style = MaterialTheme.typography.bodyLarge,
  )

  if (isBoulderingArea) {
    VScaleGradeSlider(
      modifier = Modifier
        .fillMaxWidth()
        .wrapContentHeight(),
      filterId = climbFilter.id,
      minBoulderGrade = climbFilter.minBoulderGrade,
      maxBoulderGrade = climbFilter.maxBoulderGrade,
      onUiAction = onUiAction,
    )
  } else {
    YdsGradeSlider(
      modifier = Modifier
        .fillMaxWidth()
        .wrapContentHeight(),
      filterId = climbFilter.id,
      minRopeGrade = climbFilter.minRopeGrade,
      maxRopeGrade = climbFilter.maxRopeGrade,
      onUiAction = onUiAction,
    )
  }

  Row(
    modifier = Modifier.fillMaxWidth()
      .padding(top = 16.dp),
    horizontalArrangement = spacedBy(16.dp),
  ) {
    OutlinedButton(
      modifier = Modifier.weight(.5f),
      onClick = { onUiAction(CancelClick) },
    ) {
      Text(
        text = stringResource(Res.string.climb_filter_sheet_cancel_button_label),
        color = MaterialTheme.colorScheme.primary,
      )
    }
    Button(
      modifier = Modifier.weight(.5f),
      onClick = { onUiAction(ApplyClick) },
    ) {
      Text(
        text = stringResource(Res.string.climb_filter_sheet_apply_button_label),
      )
    }
  }
}

@Composable
private fun YdsGradeSlider(
  filterId: String,
  minRopeGrade: YdsGrade,
  maxRopeGrade: YdsGrade,
  onUiAction: (ClimbFilterUiAction) -> Unit,
  modifier: Modifier = Modifier,
) = Row(
  modifier = modifier,
  verticalAlignment = Alignment.CenterVertically,
  horizontalArrangement = spacedBy(8.dp),
) {
  val rangeValues = remember { YdsGrade.entries.filterNot { it.displayName.contains(Regex("[+\\-/]")) } }
  var sliderPosition by remember(filterId) {
    mutableStateOf(
      rangeValues.indexOf(minRopeGrade).toFloat()..rangeValues.indexOf(maxRopeGrade).toFloat(),
    )
  }
  Text(
    modifier = Modifier.weight(0.12f),
    text = rangeValues[sliderPosition.start.toInt()].displayName,
    style = MaterialTheme.typography.bodyMedium,
    overflow = TextOverflow.Visible,
    maxLines = 1,
  )

  val rangeSliderState = rememberRangeSliderState(
    startValue = sliderPosition.start,
    endValue = sliderPosition.endInclusive,
    steps = rangeValues.size - 2,
    trackRange = 0f..rangeValues.lastIndex.toFloat(),
  )

  RangeSlider(
    state = rangeSliderState,
    modifier = Modifier.weight(.76f),
    onValueChange = { range ->
      sliderPosition = range.start..range.endInclusive
    },
    onValueChangeFinished = {
      onUiAction(
        MinRopeGradeSelect(
          rangeValues[rangeSliderState.startValue.roundToInt()],
        ),
      )
      onUiAction(
        MaxRopeGradeSelect(
          rangeValues[rangeSliderState.endValue.roundToInt()],
        ),
      )
    },
    track = { state ->
      SliderDefaults.Track(
        colors = SliderDefaults.colors(),
        enabled = true,
        rangeSliderState = state,
        drawTick = { _, _ -> },
      )
    },
  )

  Text(
    modifier = Modifier.weight(0.12f),
    text = rangeValues[sliderPosition.endInclusive.toInt()].displayName,
    style = MaterialTheme.typography.bodyMedium,
    overflow = TextOverflow.Visible,
    textAlign = TextAlign.End,
    maxLines = 1,
  )
}

@Composable
private fun VScaleGradeSlider(
  filterId: String,
  minBoulderGrade: VScaleGrade,
  maxBoulderGrade: VScaleGrade,
  onUiAction: (ClimbFilterUiAction) -> Unit,
  modifier: Modifier = Modifier,
) = Row(
  modifier = modifier,
  verticalAlignment = Alignment.CenterVertically,
  horizontalArrangement = spacedBy(8.dp),
) {
  val rangeValues = remember { VScaleGrade.entries.filterNot { it.displayName.contains(Regex("[+\\-B]")) } }

  var sliderPosition by remember(filterId) {
    mutableStateOf(
      rangeValues.indexOf(minBoulderGrade).toFloat()..rangeValues.indexOf(maxBoulderGrade).toFloat(),
    )
  }
  Text(
    modifier = Modifier.weight(0.1f),
    text = rangeValues[sliderPosition.start.toInt()].displayName,
    style = MaterialTheme.typography.bodyMedium,
    overflow = TextOverflow.Visible,
    maxLines = 1,
  )

  val rangeSliderState = rememberRangeSliderState(
    startValue = sliderPosition.start,
    endValue = sliderPosition.endInclusive,
    steps = rangeValues.size - 2,
    trackRange = 0f..rangeValues.lastIndex.toFloat(),
  )

  RangeSlider(
    state = rangeSliderState,
    modifier = Modifier.weight(.9f),
    onValueChange = { range ->
      sliderPosition = range.start..range.endInclusive
    },
    onValueChangeFinished = {
      onUiAction(
        MinBoulderGradeSelect(
          rangeValues[rangeSliderState.startValue.roundToInt()],
        ),
      )
      onUiAction(
        MaxBoulderGradeSelect(
          rangeValues[rangeSliderState.endValue.roundToInt()],
        ),
      )
    },
    track = { state ->
      SliderDefaults.Track(
        colors = SliderDefaults.colors(),
        enabled = true,
        rangeSliderState = state,
        drawTick = { _, _ -> },
      )
    },
  )

  Text(
    modifier = Modifier.weight(0.1f),
    text = rangeValues[sliderPosition.endInclusive.toInt()].displayName,
    style = MaterialTheme.typography.bodyMedium,
    overflow = TextOverflow.Visible,
    textAlign = TextAlign.End,
    maxLines = 1,
  )
}

@PreviewLightDark
@Composable
private fun ClimbFilterSheetClimbingPreview() = OpenBetaTheme {
  Surface(modifier = Modifier.fillMaxSize()) {
    ClimbFilterSheetContent(
      climbFilter = ClimbFilter(
        minRopeGrade = YdsGrade.FIVE_SIX,
        maxRopeGrade = YdsGrade.FIVE_ELEVEN_B,
        type = ClimbFilter.Type.TRAD,
        pitches = ClimbFilter.Pitch.TWO,
      ),
      isBoulderingArea = false,
      onUiAction = {},
    )
  }
}

@PreviewLightDark
@Composable
private fun ClimbFilterSheetBoulderPreview() = OpenBetaTheme {
  Surface(modifier = Modifier.fillMaxSize()) {
    ClimbFilterSheetContent(
      climbFilter = ClimbFilter(
        minBoulderGrade = VScaleGrade.V_TWO_PLUS,
        maxBoulderGrade = VScaleGrade.V_ELEVEN,
      ),
      isBoulderingArea = true,
      onUiAction = {},
    )
  }
}
