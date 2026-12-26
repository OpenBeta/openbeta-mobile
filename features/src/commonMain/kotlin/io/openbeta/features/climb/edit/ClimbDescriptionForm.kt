package io.openbeta.features.climb.edit

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.toMutableStateList
import io.openbeta.data.climb.Climb
import io.openbeta.data.climb.Pitch
import io.openbeta.data.climb.Type
import io.openbeta.data.grade.YdsGrade

private val PitchTypes = listOf(
  Type.SPORT,
  Type.TRAD,
  Type.AID,
  Type.ALPINE,
  Type.ICE,
  Type.MIXED,
  Type.SNOW,
)

/**
 * Unsaved edits to the description and pitches of [climb].
 */
@Stable
internal class ClimbDescriptionForm(private val climb: Climb) {

  val descriptionState = TextFieldState(climb.description.general)
  val canEditPitches = !climb.isBoulder

  private val savedPitches = climb.pitches.map { PitchForm(it) }
  private val _allPitches = savedPitches.toMutableStateList()

  /**
   * Every pitch, including deleted ones so that their removal can be animated and undone.
   */
  val allPitches: List<PitchForm> = _allPitches
  val pitches get() = allPitches.filterNot { it.deleted }

  var expandedPitch by mutableStateOf<PitchForm?>(null)
    private set

  val description get() = descriptionState.text.toString()
  val hasDescriptionChanges get() = description.trim() != climb.description.general.trim()
  val hasPitchChanges get() = pitches != savedPitches || pitches.any { it.hasChanges }
  val hasChanges get() = hasDescriptionChanges || hasPitchChanges

  fun toggleExpanded(index: Int) {
    val pitch = pitches[index]
    expandedPitch = if (pitch == expandedPitch) null else pitch
  }

  fun addPitch() {
    val pitch = PitchForm(
      Pitch(
        id = null,
        pitchNumber = pitches.size + 1,
        description = "",
        length = null,
        boltCount = null,
        grade = climb.grade,
        types = climb.types.filter { it in PitchTypes },
      ),
    )
    _allPitches += pitch
    expandedPitch = pitch
  }

  fun deletePitch(index: Int): PitchForm = pitches[index].also { it.deleted = true }

  fun restorePitch(pitch: PitchForm) {
    pitch.deleted = false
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
  var grade by mutableStateOf(pitch.grade)
  var types by mutableStateOf(pitch.types)
    private set
  var deleted by mutableStateOf(false)

  val grades = YdsGrade.entries.map { it.displayName }.let { grades ->
    listOfNotNull(pitch.grade?.takeIf { it !in grades }) + grades
  }

  val availableTypes = PitchTypes + pitch.types.filter { it !in PitchTypes }

  private val savedPitch = toPitch()

  val length get() = lengthState.text.toString().toIntOrNull()
  val boltCount get() = boltCountState.text.toString().toIntOrNull()
  val hasChanges get() = toPitch() != savedPitch

  fun toggleType(type: Type) {
    types = if (type in types) types - type else types + type
  }

  fun toPitch(pitchNumber: Int = pitch.pitchNumber) = pitch.copy(
    pitchNumber = pitchNumber,
    description = descriptionState.text.toString(),
    length = length,
    boltCount = boltCount,
    grade = grade,
    types = types.sorted(),
  )

  private fun Int?.toFieldText() = this?.takeIf { it >= 0 }?.toString().orEmpty()
}
