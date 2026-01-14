package io.openbeta.shared.di

import io.openbeta.data.di.dataModule
import io.openbeta.deeplink.di.deeplinkModule
import io.openbeta.features.di.featuresModule
import io.openbeta.file.di.fileModule
import io.openbeta.location.di.locationModule
import io.openbeta.navigation.di.navigationModule
import io.openbeta.network.networkModule
import io.openbeta.notification.di.notificationModule
import io.openbeta.ui.common.di.commonUiModule
import io.openbeta.util.coroutines.di.coroutinesModule
import org.koin.dsl.module

val appModule = module {

  includes(
    dataModule,
    deeplinkModule,
    featuresModule,
    fileModule,
    locationModule,
    navigationModule,
    networkModule,
    notificationModule,
    coroutinesModule,
    commonUiModule,
  )
}
