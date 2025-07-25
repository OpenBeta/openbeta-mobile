package io.openbeta.util.common.id

object SafeRandomString {

  private const val ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789"
  private const val DEFAULT_LENGTH = 10

  @Suppress("detekt:MagicNumber")
  fun generate(length: Int = DEFAULT_LENGTH): String {
    val bytes = ByteArray(length)
    SecureRandom.nextBytes(bytes)
    return buildString(length) {
      repeat(length) {
        // Map byte to an index in the alphabet (0 to 61)
        val index = bytes[it].toInt().and(0xFF) % ALPHABET.length
        append(ALPHABET[index])
      }
    }
  }
}
