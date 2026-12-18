package io.openbeta.shared

import co.touchlab.kermit.ExperimentalKermitApi
import co.touchlab.kermit.Logger
import co.touchlab.kermit.Severity.Error
import co.touchlab.kermit.Severity.Info
import co.touchlab.kermit.Severity.Verbose
import co.touchlab.kermit.crashlytics.CrashlyticsLogWriter
import co.touchlab.kermit.platformLogWriter
import kotlin.experimental.ExperimentalNativeApi
import kotlin.native.Platform

/**
 * Configures logging to the console and Crashlytics.
 */
@OptIn(
  ExperimentalKermitApi::class,
  ExperimentalNativeApi::class,
)
fun setUpLogging() {
  Logger.setMinSeverity(if (Platform.isDebugBinary) Verbose else Info)

  Logger.setLogWriters(
    platformLogWriter(),
    CrashlyticsLogWriter(
      minSeverity = Info,
      minCrashSeverity = Error,
    ),
  )
}
