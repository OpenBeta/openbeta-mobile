package io.openbeta.util.common.platform

import android.os.Build

/**
 * Used to determine capabilities of the current platform (iOS or Android).
 */
actual object Platform {

  /**
   * Dynamic color schemes are supported on Android 12 and above.
   */
  actual val dynamicColorSchemeSupported = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
}
