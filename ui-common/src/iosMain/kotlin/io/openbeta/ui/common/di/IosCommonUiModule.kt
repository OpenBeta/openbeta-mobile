package io.openbeta.ui.common.di

import io.openbeta.ui.common.map.IosMapLauncher
import io.openbeta.ui.common.map.MapLauncher
import io.openbeta.ui.common.share.IosShareLauncher
import io.openbeta.ui.common.share.ShareLauncher
import io.openbeta.ui.common.web.IosWebLauncher
import io.openbeta.ui.common.web.WebLauncher
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

actual val commonUiModule = module {

  singleOf(::IosWebLauncher) bind WebLauncher::class

  singleOf(::IosMapLauncher) bind MapLauncher::class

  singleOf(::IosShareLauncher) bind ShareLauncher::class
}
