package io.openbeta.features.common.icons

/**
 * Custom Icons object that replaces the deprecated androidx.compose.material.icons library.
 * Organized to mirror the structure of the original material icons for easy migration.
 *
 * Import individual icons like:
 * - import io.openbeta.features.common.icons.filled.CalendarMonth
 * - import io.openbeta.features.common.icons.outlined.Close
 * - import io.openbeta.features.common.icons.rounded.Search
 * - import io.openbeta.features.common.icons.automirrored.filled.ArrowBack
 */
object Icons {
  object Filled

  object Outlined

  object Rounded

  // Alias for Default matching material icons behavior
  val Default = Filled

  object AutoMirrored {
    object Filled

    object Outlined

    // Alias for Default matching material icons behavior
    val Default = Filled
  }
}
