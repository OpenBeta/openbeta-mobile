package io.openbeta.shared

import co.touchlab.kermit.ExperimentalKermitApi
import co.touchlab.kermit.Logger
import co.touchlab.kermit.crashlytics.setupCrashlyticsExceptionHook

@OptIn(ExperimentalKermitApi::class)
fun setupKermitCrashlyticsIntegration() = setupCrashlyticsExceptionHook(Logger)
