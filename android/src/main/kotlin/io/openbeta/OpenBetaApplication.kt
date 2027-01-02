package io.openbeta

import android.app.Application
import android.os.StrictMode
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
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import org.koin.core.context.startKoin
import org.maplibre.compose.location.LocationPuckPlugin
import org.maplibre.compose.map.DefaultMapRuntime
import org.maplibre.compose.network.MapResourceProvider

class OpenBetaApplication : Application(), KoinComponent {

  private val mapResourceProvider: MapResourceProvider by inject()

  override fun onCreate() {
    super.onCreate()

    configureStrictMode()
    configureLogging()
    setUpKoin()
    configureMapLibre()
  }

  private fun configureStrictMode() {
    if (!BuildConfig.DEBUG) return

    StrictMode.setThreadPolicy(
      StrictMode.ThreadPolicy.Builder(StrictMode.getThreadPolicy())
        .detectDiskReads()
        .detectDiskWrites()
        .detectCustomSlowCalls()
        .penaltyLog()
        .build(),
    )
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

  private fun configureMapLibre() = DefaultMapRuntime.configure {
    resourceProvider = mapResourceProvider
    plugins += LocationPuckPlugin
  }
}
