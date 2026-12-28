package io.openbeta.features.common

import androidx.compose.foundation.layout.Arrangement.Absolute.spacedBy
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.openbeta.data.location.Location
import io.openbeta.data.settings.LengthUnit
import io.openbeta.features.common.icons.Icons
import io.openbeta.features.common.icons.filled.BoltHanger
import io.openbeta.features.common.icons.filled.CalendarMonth
import io.openbeta.features.common.icons.filled.EditCalendar
import io.openbeta.features.common.icons.filled.Height
import io.openbeta.features.common.icons.filled.LocationOn
import io.openbeta.features.common.icons.filled.Person
import io.openbeta.ui.common.compose.bold
import io.openbeta.ui.common.compose.clickable
import io.openbeta.ui.common.compose.underline
import io.openbeta.ui.common.theme.OpenBetaTheme
import io.openbeta.util.common.date.monthYearFormat
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.metadata_card_bolts_title
import openbeta.features.generated.resources.metadata_card_created_title
import openbeta.features.generated.resources.metadata_card_fa_title
import openbeta.features.generated.resources.metadata_card_height_title
import openbeta.features.generated.resources.metadata_card_height_unknown
import openbeta.features.generated.resources.metadata_card_location_title
import openbeta.features.generated.resources.metadata_card_number_of_pitches
import openbeta.features.generated.resources.metadata_card_updated_title
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun MetadataCard(
  modifier: Modifier = Modifier,
  isBoulder: Boolean = false,
  height: Int? = null,
  lengthUnit: LengthUnit = LengthUnit.Metric,
  pitches: Int? = null,
  boltCount: Int? = null,
  location: Location? = null,
  createdAt: String? = null,
  updatedAt: String? = null,
  firstAscent: String? = null,
  onLocationClick: () -> Unit,
) = Card(
  modifier = modifier,
) {
  Column(
    modifier = Modifier.padding(16.dp),
    verticalArrangement = spacedBy(8.dp),
  ) {
    if (height != null || pitches != null) {
      Height(
        modifier = Modifier.fillMaxWidth(),
        isBoulder = isBoulder,
        height = height,
        lengthUnit = lengthUnit,
        pitches = pitches,
      )
    }

    boltCount?.let {
      Bolts(
        modifier = Modifier.fillMaxWidth(),
        boltCount = boltCount,
      )
    }

    location?.let {
      Location(
        modifier = Modifier.fillMaxWidth(),
        location = location,
        onClick = { onLocationClick() },
      )
    }

    Column(
      verticalArrangement = spacedBy(2.dp),
    ) {
      createdAt?.let { created ->
        CreatedDate(
          created = created,
        )
      }

      updatedAt?.let { updated ->
        UpdatedDate(
          updated = updated,
        )
      }
    }

    firstAscent?.let { fa ->
      if (fa.isEmpty()) return@let
      FirstAscent(
        modifier = Modifier.fillMaxWidth(),
        firstAscent = fa,
      )
    }
  }
}

@Composable
private fun Height(
  isBoulder: Boolean,
  height: Int?,
  lengthUnit: LengthUnit,
  pitches: Int?,
  modifier: Modifier = Modifier,
) = Row(
  modifier = modifier,
  verticalAlignment = Alignment.Top,
) {
  val heightString = buildAnnotatedString {
    bold { append(stringResource(Res.string.metadata_card_height_title)) }

    append(" ")

    height?.let {
      append(
        lengthText(
          meters = height,
          unit = lengthUnit,
        ),
      )
    } ?: append(stringResource(Res.string.metadata_card_height_unknown))

    pitches?.let {
      if (isBoulder) return@let
      append(" • ")
      append(
        pluralStringResource(
          resource = Res.plurals.metadata_card_number_of_pitches,
          quantity = pitches,
          formatArgs = arrayOf(pitches),
        ),
      )
    }
  }

  Icon(
    modifier = Modifier.size(20.dp),
    imageVector = Icons.Default.Height,
    contentDescription = null,
  )

  Text(
    modifier = Modifier.padding(start = 4.dp),
    text = heightString,
    style = MaterialTheme.typography.titleSmall,
    maxLines = 1,
    textAlign = TextAlign.Start,
    overflow = TextOverflow.Ellipsis,
  )
}

@Composable
private fun Bolts(
  boltCount: Int,
  modifier: Modifier = Modifier,
) = Row(
  modifier = modifier,
  verticalAlignment = Alignment.Top,
) {
  val boltsText = buildAnnotatedString {
    bold { append(stringResource(Res.string.metadata_card_bolts_title)) }
    append(" ")
    append(boltCount.toString())
  }

  Icon(
    modifier = Modifier.size(20.dp),
    imageVector = Icons.Default.BoltHanger,
    contentDescription = null,
  )

  Text(
    modifier = Modifier.padding(start = 4.dp),
    text = boltsText,
    style = MaterialTheme.typography.titleSmall,
    maxLines = 1,
    overflow = TextOverflow.Ellipsis,
  )
}

@Composable
private fun Location(
  location: Location,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) = Row(
  modifier = modifier,
  verticalAlignment = Alignment.Top,
) {
  val locationString = buildAnnotatedString {
    bold { append(stringResource(Res.string.metadata_card_location_title)) }

    append(" ")

    underline {
      clickable(
        tag = "location",
        onClick = { onClick() },
      ) {
        append(location.displayString)
      }
    }
  }

  Icon(
    modifier = Modifier.size(20.dp),
    imageVector = Icons.Default.LocationOn,
    contentDescription = null,
  )

  Text(
    modifier = Modifier.padding(start = 4.dp),
    text = locationString,
    style = MaterialTheme.typography.titleSmall,
    maxLines = 1,
    textAlign = TextAlign.Start,
    overflow = TextOverflow.Ellipsis,
  )
}

@Composable
private fun CreatedDate(
  created: String?,
  modifier: Modifier = Modifier,
) = Row(
  modifier = modifier,
) {
  val createdDateText = buildAnnotatedString {
    bold { append(stringResource(Res.string.metadata_card_created_title)) }
    append(" ")
    append(created.orEmpty())
  }

  Icon(
    modifier = Modifier.size(20.dp),
    imageVector = Icons.Default.CalendarMonth,
    contentDescription = null,
  )

  Text(
    modifier = Modifier.padding(start = 4.dp),
    text = createdDateText,
    style = MaterialTheme.typography.titleSmall,
    maxLines = 1,
    overflow = TextOverflow.Ellipsis,
  )
}

@Composable
private fun UpdatedDate(
  updated: String?,
  modifier: Modifier = Modifier,
) = Row(
  modifier = modifier,
) {
  val updatedDateText = buildAnnotatedString {
    bold { append(stringResource(Res.string.metadata_card_updated_title)) }
    append(" ")
    append(updated.orEmpty())
  }

  Icon(
    modifier = Modifier.size(20.dp),
    imageVector = Icons.Default.EditCalendar,
    contentDescription = null,
  )

  Text(
    modifier = Modifier.padding(start = 4.dp),
    text = updatedDateText,
    style = MaterialTheme.typography.titleSmall,
    maxLines = 1,
    overflow = TextOverflow.Ellipsis,
  )
}

@Composable
private fun FirstAscent(
  firstAscent: String,
  modifier: Modifier = Modifier,
) = Row(
  modifier = modifier,
  verticalAlignment = Alignment.Top,
) {
  val firstAscentText = buildAnnotatedString {
    bold { append(stringResource(Res.string.metadata_card_fa_title)) }
    append(" ")
    append(firstAscent)
  }

  Icon(
    modifier = Modifier.size(20.dp),
    imageVector = Icons.Default.Person,
    contentDescription = null,
  )

  Text(
    modifier = Modifier.padding(start = 4.dp),
    text = firstAscentText,
    style = MaterialTheme.typography.titleSmall,
  )
}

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
        day = 12,
      ).monthYearFormat(),
      updatedAt = LocalDate(
        year = 2024,
        month = Month.JANUARY,
        day = 1,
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
        day = 12,
      ).monthYearFormat(),
      updatedAt = LocalDate(
        year = 2024,
        month = Month.JANUARY,
        day = 1,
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
