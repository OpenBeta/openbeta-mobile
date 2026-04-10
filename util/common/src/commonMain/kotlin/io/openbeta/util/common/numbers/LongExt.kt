package io.openbeta.util.common.numbers

private const val BYTES_PER_MB = 1024.0 * 1024.0

fun Long.toMb() = (this / BYTES_PER_MB).toInt()
