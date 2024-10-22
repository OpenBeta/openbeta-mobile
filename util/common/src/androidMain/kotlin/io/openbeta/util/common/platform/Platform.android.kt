package io.openbeta.util.common.platform

import android.os.Build

@Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")
actual object Platform {

  actual val dynamicColorSchemeSupported = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
}
