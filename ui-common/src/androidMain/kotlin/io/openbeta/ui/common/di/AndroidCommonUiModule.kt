package io.openbeta.ui.common.di

import io.openbeta.ui.common.intent.IntentLauncher
import io.openbeta.ui.common.map.AndroidMapLauncher
import io.openbeta.ui.common.map.MapLauncher
import io.openbeta.ui.common.share.AndroidShareLauncher
import io.openbeta.ui.common.share.ShareLauncher
import io.openbeta.ui.common.web.AndroidWebLauncher
import io.openbeta.ui.common.web.WebLauncher
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

actual val commonUiModule = module {

  singleOf(::IntentLauncher)

  singleOf(::AndroidWebLauncher) bind WebLauncher::class

  singleOf(::AndroidMapLauncher) bind MapLauncher::class

  singleOf(::AndroidShareLauncher) bind ShareLauncher::class
}
