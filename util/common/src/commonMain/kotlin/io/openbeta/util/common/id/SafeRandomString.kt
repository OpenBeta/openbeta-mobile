package io.openbeta.util.common.id

/**
 * Generates cryptographically secure random strings that only contain letters and digits.
 */
object SafeRandomString {

  private const val ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789"
  private const val DEFAULT_LENGTH = 10

  /**
   * @return a random string of [length] letters and digits.
   */
  @Suppress("detekt:MagicNumber")
  fun generate(length: Int = DEFAULT_LENGTH): String {
    val bytes = ByteArray(length)
    SecureRandom.nextBytes(bytes)
    return buildString(length) {
      repeat(length) { n ->
        // Map byte to an index in the alphabet (0 to 61)
        val index = bytes[n].toInt().and(0xFF) % ALPHABET.length
        append(ALPHABET[index])
      }
    }
  }
}
