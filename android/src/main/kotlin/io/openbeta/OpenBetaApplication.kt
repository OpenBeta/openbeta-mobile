package io.openbeta

import android.app.Application
import co.touchlab.kermit.LogcatWriter
import co.touchlab.kermit.Logger
import io.openbeta.di.androidAppModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.maplibre.android.MapLibre

class OpenBetaApplication : Application() {

  override fun onCreate() {
    super.onCreate()

    configureLogging()
    setUpKoin()
    setUpMapLibre()
  }

  private fun configureLogging() = Logger.addLogWriter(LogcatWriter())

  private fun setUpKoin() = startKoin {
    androidContext(this@OpenBetaApplication)
    if (BuildConfig.DEBUG) {
      androidLogger()
    }

    modules(androidAppModule)
  }

  private fun setUpMapLibre() {
    MapLibre.getInstance(this)
  }
}
