package io.openbeta.features.climb

import androidx.compose.foundation.layout.Arrangement.Absolute.spacedBy
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.openbeta.data.settings.LengthUnit
import io.openbeta.features.common.lengthText
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.climb_screen_pitch_bolts
import openbeta.features.generated.resources.climb_screen_pitch_header
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun PitchHeader(
  pitchNumber: Int,
  grade: String?,
  length: Int?,
  lengthUnit: LengthUnit,
  boltCount: Int?,
  modifier: Modifier = Modifier,
) = Column(
  modifier = modifier,
  verticalArrangement = spacedBy(4.dp),
) {
  val title = listOfNotNull(
    stringResource(Res.string.climb_screen_pitch_header, pitchNumber),
    grade?.takeIf { it.isNotBlank() },
  ).joinToString(" • ")
  val subtitle = listOfNotNull(
    length?.takeIf { it > 0 }?.let { meters ->
      lengthText(
        meters = meters,
        unit = lengthUnit,
      )
    },
    boltCount?.takeIf { it > 0 }?.let {
      pluralStringResource(Res.plurals.climb_screen_pitch_bolts, it, it)
    },
  ).joinToString(" • ")

  Text(
    text = title,
    style = MaterialTheme.typography.titleMedium,
  )

  if (subtitle.isNotEmpty()) {
    Text(
      text = subtitle,
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}
