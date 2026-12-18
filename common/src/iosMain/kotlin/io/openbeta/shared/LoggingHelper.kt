package io.openbeta.shared

import co.touchlab.kermit.Logger
import co.touchlab.kermit.Severity.Info
import co.touchlab.kermit.Severity.Verbose
import kotlin.experimental.ExperimentalNativeApi
import kotlin.native.Platform

/**
 * Configures logging.
 */
@OptIn(ExperimentalNativeApi::class)
fun setUpLogging() = Logger.setMinSeverity(if (Platform.isDebugBinary) Verbose else Info)
