package io.openbeta

import android.app.Application
import io.openbeta.di.androidAppModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

class OpenBetaApplication : Application() {

  override fun onCreate() {
    super.onCreate()

    setUpKoin()
  }

  private fun setUpKoin() = startKoin {
    androidContext(this@OpenBetaApplication)
    if (BuildConfig.DEBUG) {
      androidLogger()
    }

    modules(androidAppModule)
  }
}
