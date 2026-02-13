package io.openbeta.features.common

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.mikepenz.markdown.compose.Markdown
import com.mikepenz.markdown.m3.markdownColor
import com.mikepenz.markdown.m3.markdownTypography

@Composable
internal fun MarkdownView(
  text: String,
  modifier: Modifier = Modifier,
) = Markdown(
  content = text,
  modifier = modifier,
  colors = markdownColor(),
  typography = markdownTypography(
    h1 = MaterialTheme.typography.headlineMedium,
    h2 = MaterialTheme.typography.titleLarge,
    h3 = MaterialTheme.typography.titleMedium,
    h4 = MaterialTheme.typography.titleMedium,
    h5 = MaterialTheme.typography.titleMedium,
    h6 = MaterialTheme.typography.titleMedium,
    text = MaterialTheme.typography.bodyMedium,
    code = MaterialTheme.typography.bodyMedium,
    inlineCode = MaterialTheme.typography.bodyMedium,
    quote = MaterialTheme.typography.bodyMedium,
    paragraph = MaterialTheme.typography.bodyMedium,
    ordered = MaterialTheme.typography.bodyMedium,
    bullet = MaterialTheme.typography.bodyMedium,
    list = MaterialTheme.typography.bodyMedium,
  ),
)
