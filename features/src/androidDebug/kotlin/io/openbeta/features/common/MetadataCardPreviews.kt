package io.openbeta.features.common

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.openbeta.data.location.Location
import io.openbeta.ui.common.theme.OpenBetaTheme
import io.openbeta.util.common.date.monthYearFormat
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month

@PreviewLightDark
@Composable
private fun MetadataCardPreview() = OpenBetaTheme {
  Surface {
    MetadataCard(
      modifier = Modifier.padding(16.dp),
      location = Location(
        latitude = 123.45678,
        longitude = 987.6543,
      ),
      createdAt = LocalDate(
        year = 2023,
        month = Month.DECEMBER,
        dayOfMonth = 12,
      ).monthYearFormat(),
      updatedAt = LocalDate(
        year = 2024,
        month = Month.JANUARY,
        dayOfMonth = 1,
      ).monthYearFormat(),
      onLocationClick = { },
      firstAscent = "Joe Williams",
    )
  }
}

@PreviewLightDark
@Composable
private fun MetadataCardPreviewNoLocation() = OpenBetaTheme {
  Surface {
    MetadataCard(
      modifier = Modifier.padding(16.dp),
      location = null,
      createdAt = LocalDate(
        year = 2023,
        month = Month.DECEMBER,
        dayOfMonth = 12,
      ).monthYearFormat(),
      updatedAt = LocalDate(
        year = 2024,
        month = Month.JANUARY,
        dayOfMonth = 1,
      ).monthYearFormat(),
      onLocationClick = { },
      firstAscent = "Joe Williams",
    )
  }
}

@PreviewLightDark
@Composable
private fun MetadataCardPreviewNoDates() = OpenBetaTheme {
  Surface {
    MetadataCard(
      modifier = Modifier.padding(16.dp),
      location = Location(
        latitude = 123.45678,
        longitude = 987.6543,
      ),
      createdAt = null,
      updatedAt = null,
      onLocationClick = { },
      firstAscent = "Joe Williams",
    )
  }
}
