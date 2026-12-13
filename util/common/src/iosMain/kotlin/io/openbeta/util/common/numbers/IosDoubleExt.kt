package io.openbeta.util.common.numbers

import platform.Foundation.NSNumber
import platform.Foundation.NSNumberFormatter

/**
 * @return the number formatted with the decimal format [pattern], e.g. "####.00000".
 */
actual fun Double.format(pattern: String): String {
  val numberFormatter = NSNumberFormatter()
  numberFormatter.positiveFormat = pattern
  return checkNotNull(numberFormatter.stringFromNumber(NSNumber(this))) {
    "Invalid pattern $pattern"
  }
}
