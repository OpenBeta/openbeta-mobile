package io.openbeta.util.common.id

expect object SecureRandom {

  fun nextBytes(bytes: ByteArray)
}
