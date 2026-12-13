package io.openbeta.util.common.id

import java.security.SecureRandom

/**
 * Source of cryptographically secure random bytes backed by [java.security.SecureRandom].
 */
actual object SecureRandom {

  private val random = SecureRandom()

  /**
   * Fills [bytes] with random bytes.
   */
  actual fun nextBytes(bytes: ByteArray): Unit = random.nextBytes(bytes)
}
