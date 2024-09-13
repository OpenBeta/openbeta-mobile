package io.openbeta.util.markdown.processor

import io.openbeta.util.markdown.MarkdownElement

interface MarkdownLineProcessor {

  fun canProcessLine(line: String): Boolean

  fun processLine(line: String): MarkdownElement
}
