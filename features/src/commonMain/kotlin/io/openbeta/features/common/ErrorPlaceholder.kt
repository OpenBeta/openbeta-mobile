package io.openbeta.features.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import openbeta.features.generated.resources.Res
import openbeta.features.generated.resources.common_retry_label
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ErrorPlaceholder(
  image: ImageVector,
  message: String,
  modifier: Modifier = Modifier,
  onRetryClick: () -> Unit = { },
  enabled: Boolean = true,
  showRetry: Boolean = false,
) = Column(
  modifier = modifier,
  verticalArrangement = Arrangement.spacedBy(
    space = 8.dp,
    alignment = Alignment.CenterVertically,
  ),
  horizontalAlignment = Alignment.CenterHorizontally,
) {
  Icon(
    modifier = Modifier.size(64.dp),
    imageVector = image,
    contentDescription = null,
  )
  Text(message)
  if (showRetry) {
    Button(
      enabled = enabled,
      onClick = { onRetryClick() },
    ) {
      Text(stringResource(Res.string.common_retry_label))
    }
  }
}
