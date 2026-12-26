package io.openbeta.features.climb.edit

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import io.openbeta.data.climb.Climb
import io.openbeta.data.climb.Pitch

/**
 * Unsaved edits to the description and pitches of [climb].
 */
@Stable
internal class ClimbDescriptionForm(private val climb: Climb) {

  val descriptionState = TextFieldState(climb.description.general)
  val pitches = climb.pitches.map { PitchForm(it) }

  var expandedPitch by mutableStateOf<PitchForm?>(null)
    private set

  val description get() = descriptionState.text.toString()
  val hasDescriptionChanges get() = description.trim() != climb.description.general.trim()
  val hasPitchChanges get() = pitches.any { it.hasChanges }
  val hasChanges get() = hasDescriptionChanges || hasPitchChanges

  fun toggleExpanded(index: Int) {
    val pitch = pitches[index]
    expandedPitch = if (pitch == expandedPitch) null else pitch
  }
}

/**
 * Unsaved edits to [pitch].
 */
@Stable
internal class PitchForm(private val pitch: Pitch) {

  val lengthState = TextFieldState(pitch.length.toFieldText())
  val boltCountState = TextFieldState(pitch.boltCount.toFieldText())
  val descriptionState = TextFieldState(pitch.description)
  val grade = pitch.grade

  private val savedPitch = toPitch()

  val length get() = lengthState.text.toString().toIntOrNull()
  val boltCount get() = boltCountState.text.toString().toIntOrNull()
  val hasChanges get() = toPitch() != savedPitch

  fun toPitch() = pitch.copy(
    description = descriptionState.text.toString(),
    length = length,
    boltCount = boltCount,
  )

  private fun Int?.toFieldText() = this?.takeIf { it >= 0 }?.toString().orEmpty()
}
