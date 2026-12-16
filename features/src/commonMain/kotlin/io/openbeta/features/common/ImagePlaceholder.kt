package io.openbeta.features.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.openbeta.features.common.icons.Icons
import io.openbeta.features.common.icons.filled.Image
import io.openbeta.ui.common.theme.OpenBetaTheme

@Composable
internal fun ImagePlaceholder(
  modifier: Modifier = Modifier,
  icon: ImageVector = Icons.Filled.Image,
  text: String? = null,
  onClick: () -> Unit = { },
) = Card(
  modifier = modifier,
  shape = RoundedCornerShape(32.dp),
  onClick = onClick,
) {
  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(horizontal = 32.dp),
    verticalArrangement = Arrangement.spacedBy(
      space = 16.dp,
      alignment = Alignment.CenterVertically,
    ),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Icon(
      modifier = Modifier.size(48.dp),
      imageVector = icon,
      contentDescription = null,
    )

    if (text == null) return@Column

    Text(
      text = text,
      style = MaterialTheme.typography.bodyMedium,
      textAlign = TextAlign.Center,
    )
  }
}

@Preview
@Composable
private fun ImagePlaceholderPreview() = OpenBetaTheme {
  Surface {
    ImagePlaceholder(
      modifier = Modifier
        .padding(16.dp)
        .height(250.dp),
    )
  }
}

@Preview
@Composable
private fun ImagePlaceholderWithTextPreview() = OpenBetaTheme {
  Surface {
    ImagePlaceholder(
      modifier = Modifier
        .padding(16.dp)
        .height(250.dp),
      text = "No images yet. Sign in to upload your own.",
    )
  }
}
