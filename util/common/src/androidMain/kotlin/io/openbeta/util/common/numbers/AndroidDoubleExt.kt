package io.openbeta.util.common.numbers

import java.text.DecimalFormat

/**
 * @return the number formatted with the decimal format [pattern], e.g. "####.00000".
 */
actual fun Double.format(pattern: String): String = DecimalFormat(pattern).format(this)
