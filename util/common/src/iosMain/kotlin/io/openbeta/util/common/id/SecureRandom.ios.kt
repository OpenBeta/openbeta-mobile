package io.openbeta.util.common.id

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import platform.Security.SecRandomCopyBytes
import platform.Security.kSecRandomDefault

actual object SecureRandom {

  @OptIn(ExperimentalForeignApi::class)
  actual fun nextBytes(bytes: ByteArray) {
    bytes.usePinned {
      SecRandomCopyBytes(kSecRandomDefault, bytes.size.toULong(), it.addressOf(0))
    }
  }
}
