package io.openbeta

import android.app.Application
import co.touchlab.kermit.ExperimentalKermitApi
import co.touchlab.kermit.LogcatWriter
import co.touchlab.kermit.Logger
import co.touchlab.kermit.Severity
import co.touchlab.kermit.Severity.Info
import co.touchlab.kermit.Severity.Verbose
import co.touchlab.kermit.crashlytics.CrashlyticsLogWriter
import io.openbeta.di.androidAppModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

class OpenBetaApplication : Application() {

  override fun onCreate() {
    super.onCreate()

    configureLogging()
    setUpKoin()
  }

  @OptIn(ExperimentalKermitApi::class)
  private fun configureLogging() = with(Logger) {
    setMinSeverity(if (BuildConfig.DEBUG) Verbose else Info)

    setLogWriters(
      LogcatWriter(),
      CrashlyticsLogWriter(
        minSeverity = Info,
        minCrashSeverity = Severity.Error,
      ),
    )
  }

  private fun setUpKoin() = startKoin {
    androidContext(this@OpenBetaApplication)
    if (BuildConfig.DEBUG) {
      androidLogger()
    }

    modules(androidAppModule)
  }
}
