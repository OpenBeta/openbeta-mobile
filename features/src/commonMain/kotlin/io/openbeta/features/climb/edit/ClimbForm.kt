package io.openbeta.features.climb.edit

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import io.openbeta.data.climb.Climb
import io.openbeta.data.climb.Type
import io.openbeta.data.grade.VScaleGrade
import io.openbeta.data.grade.YdsGrade
import io.openbeta.data.settings.LengthUnit

/**
 * Unsaved edits to the details of [climb], with its height entered in [lengthUnit].
 */
@Stable
internal class ClimbForm(
  private val climb: Climb,
  val lengthUnit: LengthUnit,
) {

  private val savedHeight = climb.length ?: 0
  private val heightForm = LengthForm(
    savedMeters = savedHeight,
    unit = lengthUnit,
  )

  val nameState = TextFieldState(climb.name)
  val heightState get() = heightForm.state
  private val savedBoltCount = climb.boltCount?.takeIf { it >= 0 }
  val boltCountState = TextFieldState(savedBoltCount?.toString().orEmpty())
  var types by mutableStateOf(climb.types)
    private set
  var grade by mutableStateOf(climb.grade)

  val availableTypes = listOf(
    Type.SPORT,
    Type.TRAD,
    Type.BOULDERING,
    Type.TR,
    Type.AID,
    Type.ALPINE,
    Type.ICE,
    Type.MIXED,
    Type.SNOW,
    Type.DEEP_WATER_SOLO,
  )

  val isBoulder get() = Type.BOULDERING in types

  private val savedGradeOnSelectedScale get() = climb.grade.takeIf { isBoulder == climb.isBoulder }

  val grades: List<String>
    get() {
      val scale = if (isBoulder) {
        VScaleGrade.entries.map { it.displayName }
      } else {
        YdsGrade.entries.map { it.displayName }
      }
      return listOfNotNull(savedGradeOnSelectedScale?.takeIf { it !in scale }) + scale
    }

  val name get() = nameState.text.toString().trim()
  val height get() = if (heightState.text.isEmpty()) 0 else heightForm.meters

  /**
   * The edited height, or null if it is unchanged. An unchanged height can be the total height of the pitches, which
   * would stop following them if it was saved.
   */
  val newHeight get() = height.takeIf { it != savedHeight }

  val boltCount get() = boltCountState.text.toString().toIntOrNull()

  val isNameValid get() = name.isNotEmpty()
  val areTypesValid get() = types.isNotEmpty()

  /**
   * False if a saved grade was removed, since grades can only be replaced.
   */
  val isGradeValid get() = grade != null || climb.grade == null

  /**
   * False if a saved height was removed, since heights can only be replaced.
   */
  val isHeightValid get() = height?.let { it > 0 || it == savedHeight } == true

  /**
   * False if a saved bolt count was removed, since bolt counts can only be replaced.
   */
  val isBoltCountValid get() = boltCount != null || boltCountState.text.isEmpty() && savedBoltCount == null

  val isValid get() = isNameValid && areTypesValid && isGradeValid && isHeightValid && isBoltCountValid

  val hasChanges
    get() = name != climb.name.trim() ||
      types.toSet() != climb.types.toSet() ||
      grade != climb.grade ||
      height != savedHeight ||
      boltCount != savedBoltCount

  fun toggleType(type: Type) {
    types = if (type in types) types - type else types + type
    if (type == Type.BOULDERING) grade = savedGradeOnSelectedScale
  }
}
