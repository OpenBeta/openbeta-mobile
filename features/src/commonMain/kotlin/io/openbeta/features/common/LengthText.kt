package io.openbeta.features.common

import androidx.compose.runtime.Composable
import io.openbeta.data.settings.LengthUnit
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.common_length_feet
import openbeta.features.generated.resources.common_length_meters
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun lengthText(
  meters: Int,
  unit: LengthUnit,
): String {
  val resource = when (unit) {
    LengthUnit.Metric -> Res.string.common_length_meters
    LengthUnit.Imperial -> Res.string.common_length_feet
  }
  return stringResource(resource, unit.fromMeters(meters))
}
