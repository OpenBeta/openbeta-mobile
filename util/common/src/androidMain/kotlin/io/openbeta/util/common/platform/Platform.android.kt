package io.openbeta.util.common.platform

import android.os.Build

actual object Platform {

  actual val dynamicColorSchemeSupported = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
}
