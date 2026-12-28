package io.openbeta.features.climb.edit

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Stable
import io.openbeta.data.climb.Climb

/**
 * Unsaved edits to the details of [climb].
 */
@Stable
internal class ClimbForm(
  private val climb: Climb,
) {

  val nameState = TextFieldState(climb.name)

  val name get() = nameState.text.toString().trim()

  val isNameValid get() = name.isNotEmpty()

  val hasChanges get() = name != climb.name.trim()
}
