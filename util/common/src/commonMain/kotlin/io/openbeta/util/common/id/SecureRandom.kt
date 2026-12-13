package io.openbeta.util.common.id

/**
 * Platform source of cryptographically secure random bytes.
 */
expect object SecureRandom {

  /**
   * Fills [bytes] with random bytes.
   */
  fun nextBytes(bytes: ByteArray)
}
