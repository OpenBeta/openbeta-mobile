package io.openbeta.features.common

import androidx.compose.foundation.layout.Arrangement.Absolute.spacedBy
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.openbeta.features.common.icons.Icons
import io.openbeta.features.common.icons.filled.Star
import io.openbeta.ui.common.theme.OpenBetaTheme
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.common_star_rating_button_content_description
import openbeta.features.generated.resources.common_star_rating_content_description
import org.jetbrains.compose.resources.stringResource

private const val MAX_STARS = 4

@Composable
internal fun StarRating(
  stars: Double,
  modifier: Modifier = Modifier,
  starSize: Dp = 24.dp,
) {
  val description = stringResource(Res.string.common_star_rating_content_description, stars, MAX_STARS)

  Row(
    modifier = modifier.semantics {
      contentDescription = description
      role = Role.Image
    },
  ) {
    repeat(MAX_STARS) { index ->
      Star(
        filledFraction = (stars - index).toFloat().coerceIn(
          minimumValue = 0f,
          maximumValue = 1f,
        ),
        size = starSize,
      )
    }
  }
}

@Composable
internal fun StarRatingButtons(
  selectedStars: Int?,
  onStarsClick: (Int) -> Unit,
  modifier: Modifier = Modifier,
) = Row(
  modifier = modifier.selectableGroup(),
) {
  for (stars in 1..MAX_STARS) {
    val description = stringResource(Res.string.common_star_rating_button_content_description, stars, MAX_STARS)

    Star(
      modifier = Modifier
        .clip(CircleShape)
        .selectable(
          selected = stars == selectedStars,
          role = Role.RadioButton,
          onClick = { onStarsClick(stars) },
        )
        .semantics { contentDescription = description }
        .padding(8.dp),
      filledFraction = if (selectedStars != null && stars <= selectedStars) 1f else 0f,
      size = 32.dp,
    )
  }
}

@Composable
private fun Star(
  filledFraction: Float,
  size: Dp,
  modifier: Modifier = Modifier,
) = Box(modifier = modifier) {
  Icon(
    modifier = Modifier.size(size),
    imageVector = Icons.Filled.Star,
    contentDescription = null,
    tint = MaterialTheme.colorScheme.outlineVariant,
  )
  Icon(
    modifier = Modifier
      .size(size)
      .drawWithContent {
        clipRect(right = this.size.width * filledFraction) {
          this@drawWithContent.drawContent()
        }
      },
    imageVector = Icons.Filled.Star,
    contentDescription = null,
    tint = MaterialTheme.colorScheme.primary,
  )
}

@PreviewLightDark
@Composable
private fun StarRatingPreview() = OpenBetaTheme {
  Surface {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = spacedBy(8.dp),
    ) {
      StarRating(stars = 1.0)
      StarRating(stars = 2.5)
      StarRating(stars = 4.0)
      StarRatingButtons(
        selectedStars = null,
        onStarsClick = {},
      )
      StarRatingButtons(
        selectedStars = 3,
        onStarsClick = {},
      )
    }
  }
}
