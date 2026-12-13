package io.openbeta.util.common.id

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import platform.Security.SecRandomCopyBytes
import platform.Security.kSecRandomDefault

/**
 * Source of cryptographically secure random bytes backed by the Security framework.
 */
actual object SecureRandom {

  /**
   * Fills [bytes] with random bytes.
   */
  @OptIn(ExperimentalForeignApi::class)
  actual fun nextBytes(bytes: ByteArray) {
    bytes.usePinned {
      SecRandomCopyBytes(kSecRandomDefault, bytes.size.toULong(), it.addressOf(0))
    }
  }
}
