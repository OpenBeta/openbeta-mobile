package io.openbeta.features.climbfilter

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.BottomSheetDefaults.DragHandle
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.openbeta.data.climbfilter.ClimbFilter
import io.openbeta.data.grade.VScaleGrade
import io.openbeta.data.grade.YdsGrade
import io.openbeta.features.common.MenuTextField
import io.openbeta.navigation.BottomSheet
import kotlinx.serialization.Serializable
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.climb_filter_pitch
import openbeta.features.generated.resources.climb_filter_sheet_apply_button_label
import openbeta.features.generated.resources.climb_filter_sheet_boulders_title
import openbeta.features.generated.resources.climb_filter_sheet_clear_button_label
import openbeta.features.generated.resources.climb_filter_sheet_climbs_title
import openbeta.features.generated.resources.climb_filter_sheet_pitch_label
import openbeta.features.generated.resources.climb_filter_sheet_type_label
import openbeta.features.generated.resources.climb_filter_types
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import kotlin.math.roundToInt

private val LocalActionHandler = compositionLocalOf<ClimbFilterSheetActionHandler> {
  object : ClimbFilterSheetActionHandler {}
}

@Serializable
data class ClimbFilterSheet(
  private val isBoulderingArea: Boolean,
) : BottomSheet {

  @Composable
  override fun Content() {
    val viewModel = koinViewModel<ClimbFilterViewModel>()
    val viewState by viewModel.viewState.collectAsStateWithLifecycle()

    CompositionLocalProvider(LocalActionHandler provides viewModel) {
      ClimbFilterSheetContent(
        climbFilter = viewState.climbFilter,
        isBoulderingArea = isBoulderingArea,
      )
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ClimbFilterSheetContent(
  climbFilter: ClimbFilter,
  isBoulderingArea: Boolean,
) = Column(
  modifier = Modifier
    .wrapContentSize()
    .padding(horizontal = 16.dp)
    .navigationBarsPadding(),
) {
  val actionHandler = LocalActionHandler.current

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
      onClick = { actionHandler.onClearClick() },
    ) {
      Text(
        text = stringResource(Res.string.climb_filter_sheet_clear_button_label),
      )
    }
  }

  val typeNames = stringArrayResource(Res.array.climb_filter_types)

  val pitchNames = stringArrayResource(Res.array.climb_filter_pitch)
  if (!isBoulderingArea) {
    Row(
      modifier = Modifier.fillMaxWidth(),
    ) {
      MenuTextField(
        modifier = Modifier.weight(0.65f),
        label = { Res.string.climb_filter_sheet_type_label },
        options = typeNames,
        selectedIndex = climbFilter.type.ordinal,
        onSelectedIndexChange = { actionHandler.onTypeSelect(it) },
      )

      Spacer(modifier = Modifier.width(16.dp))

      MenuTextField(
        modifier = Modifier.weight(0.35f),
        label = { Res.string.climb_filter_sheet_pitch_label },
        options = pitchNames,
        selectedIndex = climbFilter.pitches.ordinal,
        onSelectedIndexChange = { actionHandler.onPitchSelect(it) },
      )
    }
  }

  if (isBoulderingArea) {
    VScaleGradeSlider(
      modifier = Modifier
        .fillMaxWidth()
        .wrapContentHeight()
        .padding(vertical = 16.dp),
      filterId = climbFilter.id,
      minBoulderGrade = climbFilter.minBoulderGrade,
      maxBoulderGrade = climbFilter.maxBoulderGrade,
    )
  } else {
    YdsGradeSlider(
      modifier = Modifier
        .fillMaxWidth()
        .wrapContentHeight()
        .padding(vertical = 16.dp),
      filterId = climbFilter.id,
      minRopeGrade = climbFilter.minRopeGrade,
      maxRopeGrade = climbFilter.maxRopeGrade,
    )
  }

  Button(
    modifier = Modifier.fillMaxWidth(),
    onClick = { actionHandler.onApplyClick() },
  ) {
    Text(
      text = stringResource(Res.string.climb_filter_sheet_apply_button_label),
    )
  }
}

@Composable
private fun YdsGradeSlider(
  modifier: Modifier = Modifier,
  filterId: String,
  minRopeGrade: YdsGrade,
  maxRopeGrade: YdsGrade,
) {
  val actionHandler = LocalActionHandler.current
  val rangeValues = YdsGrade.entries.filterNot { it.displayName.contains(Regex("[+\\-/]")) }
  var sliderPosition by remember(filterId) {
    mutableStateOf(
      rangeValues.indexOf(minRopeGrade)
        .toFloat()..rangeValues.indexOf(maxRopeGrade).toFloat(),
    )
  }
  val stepSize = 1f

  Row(
    modifier = modifier,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      modifier = Modifier
        .padding(end = 8.dp)
        .weight(0.6f),
      text = rangeValues[sliderPosition.start.toInt()].displayName,
      style = MaterialTheme.typography.bodyMedium,
    )

    RangeSlider(
      modifier = Modifier.weight(3f),
      value = sliderPosition,
      onValueChange = { newRange ->
        val snappedStart = (newRange.start / stepSize).roundToInt() * stepSize
        val snappedEnd = (newRange.endInclusive / stepSize).roundToInt() * stepSize
        sliderPosition = snappedStart..snappedEnd
      },
      valueRange = 0f..rangeValues.size.toFloat(),
      onValueChangeFinished = {
        actionHandler.onMinRopeGradeSelect(rangeValues[sliderPosition.start.roundToInt()])
        actionHandler.onMaxRopeGradeSelect(rangeValues[sliderPosition.endInclusive.roundToInt()])
      },
    )

    Text(
      modifier = Modifier
        .padding(start = 8.dp)
        .weight(0.6f),
      text = rangeValues[sliderPosition.endInclusive.toInt()].displayName,
      style = MaterialTheme.typography.bodyMedium,
    )
  }
}

@Composable
private fun VScaleGradeSlider(
  modifier: Modifier = Modifier,
  filterId: String,
  minBoulderGrade: VScaleGrade,
  maxBoulderGrade: VScaleGrade,
) {
  val actionHandler = LocalActionHandler.current
  val rangeValues = VScaleGrade.entries.filterNot { it.displayName.contains(Regex("[+\\-B]")) }

  var sliderPosition by remember(filterId) {
    mutableStateOf(
      rangeValues.indexOf(minBoulderGrade)
        .toFloat()..rangeValues.indexOf(maxBoulderGrade).toFloat(),
    )
  }
  val stepSize = 1f

  Row(
    modifier = modifier,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      modifier = Modifier
        .padding(end = 8.dp)
        .weight(0.5f),
      text = rangeValues[sliderPosition.start.toInt()].displayName,
      style = MaterialTheme.typography.bodyMedium,
    )

    RangeSlider(
      modifier = Modifier.weight(3f),
      value = sliderPosition,
      onValueChange = { newRange ->
        val snappedStart = (newRange.start / stepSize).roundToInt() * stepSize
        val snappedEnd = (newRange.endInclusive / stepSize).roundToInt() * stepSize
        sliderPosition = snappedStart..snappedEnd
      },
      valueRange = 0f..rangeValues.size.toFloat(),
      onValueChangeFinished = {
        actionHandler.onMinBoulderGradeSelect(rangeValues[sliderPosition.start.roundToInt()])
        actionHandler.onMaxBoulderGradeSelect(rangeValues[sliderPosition.endInclusive.roundToInt()])
      },
    )

    Text(
      modifier = Modifier
        .padding(start = 8.dp)
        .weight(0.5f),
      text = rangeValues[sliderPosition.endInclusive.toInt()].displayName,
      style = MaterialTheme.typography.bodyMedium,
      textAlign = TextAlign.End,
    )
  }
}
