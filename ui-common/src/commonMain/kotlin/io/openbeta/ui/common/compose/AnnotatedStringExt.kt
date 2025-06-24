package io.openbeta.ui.common.compose

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle

inline fun <R : Any> AnnotatedString.Builder.color(
  color: Color,
  block: AnnotatedString.Builder.() -> R,
): R = withStyle(
  SpanStyle(color = color),
) { block() }

inline fun <R : Any> AnnotatedString.Builder.bold(block: AnnotatedString.Builder.() -> R): R = withStyle(
  SpanStyle(fontWeight = FontWeight.Bold),
) { block() }

inline fun <R : Any> AnnotatedString.Builder.underline(block: AnnotatedString.Builder.() -> R): R = withStyle(
  SpanStyle(textDecoration = TextDecoration.Underline),
) { block() }

inline fun <R : Any> AnnotatedString.Builder.url(
  url: String,
  block: AnnotatedString.Builder.() -> R,
): R = withLink(
  link = LinkAnnotation.Url(
    url = url,
    styles = TextLinkStyles(
      style = SpanStyle(
        color = Color.Unspecified,
        textDecoration = null,
      ),
    ),
  ),
) {
  block()
}

inline fun <R : Any> AnnotatedString.Builder.clickable(
  tag: String,
  crossinline onClick: () -> Unit,
  block: AnnotatedString.Builder.() -> R,
): R = withLink(
  LinkAnnotation.Clickable(
    tag = tag,
    styles = TextLinkStyles(
      style = SpanStyle(
        color = Color.Unspecified,
        textDecoration = null,
      ),
    ),
    linkInteractionListener = { onClick() },
  ),
) {
  block()
}

inline fun <R : Any> AnnotatedString.Builder.annotation(
  annotation: String,
  block: AnnotatedString.Builder.() -> R,
): R {
  val index = pushStringAnnotation(
    tag = annotation,
    annotation = annotation,
  )
  return try {
    block(this)
  } finally {
    pop(index)
  }
}

inline fun <R : Any> AnnotatedString.Builder.annotation(
  tag: String,
  annotation: String,
  block: AnnotatedString.Builder.() -> R,
): R {
  val index = pushStringAnnotation(
    tag = tag,
    annotation = annotation,
  )
  return try {
    block(this)
  } finally {
    pop(index)
  }
}

fun AnnotatedString.isAnnotatedAtIndex(
  index: Int,
  annotation: String,
) = getStringAnnotations(start = index, end = index)
  .map { it.item }
  .contains(annotation)

fun AnnotatedString.getAnnotationAt(index: Int) = getStringAnnotations(start = index, end = index)
  .map { it.item }
  .firstOrNull()
