package io.openbeta.util.common.numbers

/**
 * @return the number formatted with the decimal format [pattern], e.g. "####.00000".
 */
expect fun Double.format(pattern: String): String
