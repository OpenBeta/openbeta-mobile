package io.openbeta.util.common.numbers

private const val BYTES_PER_MB = 1024.0 * 1024.0

/**
 * @return the number of bytes converted to whole mebibytes, rounding down.
 */
fun Long.toMb() = (this / BYTES_PER_MB).toInt()
