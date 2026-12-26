package io.openbeta.data.settings

import kotlin.math.roundToInt

private const val FEET_PER_METER = 3.28084
private const val MIN_FEET_FOR_COARSE_ROUNDING = 30
private const val COARSE_ROUNDING_FEET = 5

/**
 * System of units that climb and pitch lengths are shown in.
 */
@Suppress("UndocumentedPublicProperty")
enum class LengthUnit {
  Metric,
  Imperial,
  ;

  /**
   * Converts [meters] to this unit, rounded for display.
   *
   * Lengths of 30 feet and up are rounded to the nearest 5 feet, since [meters] is not precise enough for more.
   */
  fun fromMeters(meters: Int): Int = when (this) {
    Metric -> meters
    Imperial -> roundFeet(meters * FEET_PER_METER)
  }

  /**
   * Converts [length] in this unit to the nearest meter.
   */
  fun toMeters(length: Int): Int = when (this) {
    Metric -> length
    Imperial -> (length / FEET_PER_METER).roundToInt()
  }

  private fun roundFeet(feet: Double): Int = if (feet < MIN_FEET_FOR_COARSE_ROUNDING) {
    feet.roundToInt()
  } else {
    (feet / COARSE_ROUNDING_FEET).roundToInt() * COARSE_ROUNDING_FEET
  }
}
