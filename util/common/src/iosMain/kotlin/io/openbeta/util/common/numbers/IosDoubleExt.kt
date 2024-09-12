package io.openbeta.util.common.numbers

actual fun Double.format(pattern: String): String {
  val numberFormatter = NSNumberFormatter()
  numberFormatter.positiveFormat = pattern
  return numberFormatter.stringFromNumber(NSNumber(this))
}
