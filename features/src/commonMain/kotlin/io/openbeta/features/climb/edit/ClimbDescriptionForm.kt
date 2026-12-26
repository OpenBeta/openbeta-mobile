package io.openbeta.features.climb.edit

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Stable

/**
 * Unsaved edits to the description of a climb.
 */
@Stable
internal class ClimbDescriptionForm(private val savedDescription: String) {

  val descriptionState = TextFieldState(savedDescription)
  val description get() = descriptionState.text.toString()
  val hasChanges get() = description.trim() != savedDescription.trim()
}
