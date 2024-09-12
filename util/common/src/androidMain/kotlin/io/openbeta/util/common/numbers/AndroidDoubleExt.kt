package io.openbeta.util.common.numbers

import android.icu.text.DecimalFormat

actual fun Double.format(pattern: String): String = DecimalFormat(pattern).format(this)
