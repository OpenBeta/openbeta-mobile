package io.openbeta.shared.di

import io.openbeta.data.area.AreaDownloadService
import io.openbeta.data.di.dataModule
import io.openbeta.data.map.MapSettingsRepository
import io.openbeta.data.media.ImageUploadService
import io.openbeta.data.settings.SettingsRepository
import io.openbeta.deeplink.di.deeplinkModule
import io.openbeta.features.di.featuresModule
import io.openbeta.file.di.fileModule
import io.openbeta.location.LocationService
import io.openbeta.location.di.locationModule
import io.openbeta.network.networkModule
import io.openbeta.notification.di.notificationModule
import io.openbeta.notification.snackbar.SnackbarManager
import io.openbeta.shared.AppUiModel
import io.openbeta.ui.common.di.commonUiModule
import io.openbeta.util.coroutines.di.coroutinesModule
import io.openbeta.work.di.workModule
import org.koin.dsl.module

val appModule = module {

  includes(
    dataModule,
    deeplinkModule,
    featuresModule,
    fileModule,
    locationModule,
    networkModule,
    notificationModule,
    coroutinesModule,
    commonUiModule,
    workModule,
  )

  factory<AppUiModel> {
    AppUiModel(
      settingsRepository = get<SettingsRepository>(),
      mapSettingsRepository = get<MapSettingsRepository>(),
      locationService = get<LocationService>(),
      snackbarManager = get<SnackbarManager>(),
      imageUploadService = get<ImageUploadService>(),
      areaDownloadService = get<AreaDownloadService>(),
    )
  }
}
