package io.openbeta.features.climb.edit

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Stable
import io.openbeta.data.climb.Climb

/**
 * Unsaved edits to the description of [climb].
 */
@Stable
internal class ClimbDescriptionForm(private val climb: Climb) {

  val descriptionState = TextFieldState(climb.description.general)
  val description get() = descriptionState.text.toString()
  val hasChanges get() = description.trim() != climb.description.general.trim()
}
