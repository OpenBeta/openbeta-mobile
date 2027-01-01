package io.openbeta.features.logbook

import androidx.compose.foundation.layout.Arrangement.Absolute.spacedBy
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.openbeta.data.tick.TickStats
import io.openbeta.util.common.date.longMonthDayYearFormat
import io.openbeta.util.common.date.today
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import kotlinx.datetime.monthsUntil
import kotlinx.datetime.yearsUntil
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.logbook_screen_stats_climbing_days_title
import openbeta.features.generated.resources.logbook_screen_stats_consecutive_days
import openbeta.features.generated.resources.logbook_screen_stats_days
import openbeta.features.generated.resources.logbook_screen_stats_longest_streak_title
import openbeta.features.generated.resources.logbook_screen_stats_months
import openbeta.features.generated.resources.logbook_screen_stats_sends
import openbeta.features.generated.resources.logbook_screen_stats_since
import openbeta.features.generated.resources.logbook_screen_stats_time_title
import openbeta.features.generated.resources.logbook_screen_stats_total_title
import openbeta.features.generated.resources.logbook_screen_stats_years
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

private const val MISSING_VALUE = "–"

@Composable
internal fun LogbookStats(
  stats: TickStats?,
  modifier: Modifier = Modifier,
) = Card(modifier = modifier.fillMaxWidth()) {
  Column(
    modifier = Modifier.padding(16.dp),
    verticalArrangement = spacedBy(16.dp),
  ) {
    Row(horizontalArrangement = spacedBy(8.dp)) {
      Stat(
        title = stringResource(Res.string.logbook_screen_stats_total_title),
        value = stats?.totalTicks?.toString(),
        description = pluralStringResource(Res.plurals.logbook_screen_stats_sends, stats?.totalTicks ?: 0),
        modifier = Modifier.weight(1f),
      )
      Stat(
        title = stringResource(Res.string.logbook_screen_stats_time_title),
        value = stats?.firstTickDate?.let { timeSince(it) },
        description = stats?.firstTickDate?.let {
          stringResource(Res.string.logbook_screen_stats_since, it.longMonthDayYearFormat())
        },
        modifier = Modifier.weight(1f),
      )
    }
    Row(horizontalArrangement = spacedBy(8.dp)) {
      Stat(
        title = stringResource(Res.string.logbook_screen_stats_climbing_days_title),
        value = stats?.climbingDays?.toString(),
        description = null,
        modifier = Modifier.weight(1f),
      )
      Stat(
        title = stringResource(Res.string.logbook_screen_stats_longest_streak_title),
        value = stats?.longestStreak?.toString(),
        description = pluralStringResource(
          Res.plurals.logbook_screen_stats_consecutive_days,
          stats?.longestStreak ?: 0,
        ),
        modifier = Modifier.weight(1f),
      )
    }
  }
}

@Composable
private fun Stat(
  title: String,
  value: String?,
  description: String?,
  modifier: Modifier = Modifier,
) = Column(
  modifier = modifier,
  horizontalAlignment = Alignment.CenterHorizontally,
  verticalArrangement = spacedBy(4.dp),
) {
  Text(
    text = title,
    style = MaterialTheme.typography.labelMedium,
    color = MaterialTheme.colorScheme.onSurfaceVariant,
    textAlign = TextAlign.Center,
  )
  Text(
    text = value ?: MISSING_VALUE,
    style = MaterialTheme.typography.headlineSmall,
    textAlign = TextAlign.Center,
  )
  Text(
    text = description.orEmpty(),
    style = MaterialTheme.typography.bodySmall,
    color = MaterialTheme.colorScheme.onSurfaceVariant,
    textAlign = TextAlign.Center,
  )
}

@Composable
private fun timeSince(date: LocalDate): String {
  val today = today()
  val years = date.yearsUntil(today)
  val months = date.monthsUntil(today)
  val days = date.daysUntil(today).coerceAtLeast(0)
  return when {
    years > 0 -> pluralStringResource(Res.plurals.logbook_screen_stats_years, years, years)
    months > 0 -> pluralStringResource(Res.plurals.logbook_screen_stats_months, months, months)
    else -> pluralStringResource(Res.plurals.logbook_screen_stats_days, days, days)
  }
}
