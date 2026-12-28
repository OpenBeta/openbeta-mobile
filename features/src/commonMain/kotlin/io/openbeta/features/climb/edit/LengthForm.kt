package io.openbeta.features.climb.edit

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Stable
import io.openbeta.data.settings.LengthUnit

/**
 * Unsaved edits to a length of [savedMeters], entered in [unit].
 */
@Stable
internal class LengthForm(
  private val savedMeters: Int?,
  private val unit: LengthUnit,
) {

  private val savedText = savedMeters?.let { unit.fromMeters(it) }?.toString().orEmpty()

  val state = TextFieldState(savedText)

  /**
   * Length in meters. Keeps the saved length until it is edited, since converting it to feet and back can change it.
   */
  val meters: Int?
    get() {
      val text = state.text.toString()
      return if (text == savedText) savedMeters else text.toIntOrNull()?.let { unit.toMeters(it) }
    }
}
