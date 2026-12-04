package io.openbeta.util.common.id

import java.security.SecureRandom

actual object SecureRandom {

  private val random = SecureRandom()

  actual fun nextBytes(bytes: ByteArray): Unit = random.nextBytes(bytes)
}
