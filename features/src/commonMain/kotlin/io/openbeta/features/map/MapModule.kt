package io.openbeta.features.map

import io.openbeta.data.featureflag.FeatureFlagRepository
import io.openbeta.data.map.MapDownloader
import io.openbeta.data.map.MapSettingsRepository
import io.openbeta.location.LocationService
import io.openbeta.notification.snackbar.SnackbarManager
import io.openbeta.ui.common.permissions.PermissionsService
import io.openbeta.util.coroutines.di.IoContext
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module
import kotlin.coroutines.CoroutineContext

internal val mapModule = module {

  singleOf<MapController>(::MapController)

  single {
    MapLibreMapDownloader(
      featureFlagRepository = get<FeatureFlagRepository>(),
      coroutineContext = get<CoroutineContext>(IoContext),
    )
  } bind MapDownloader::class

  factory<CragMapUiModel> { parameters ->
    CragMapUiModel(
      navigator = parameters.get<CragMapNavigator>(),
      mapSettingsRepository = get<MapSettingsRepository>(),
      snackbarManager = get<SnackbarManager>(),
      permissionsService = get<PermissionsService>(),
      mapController = get<MapController>(),
      locationService = get<LocationService>(),
    )
  }
}
