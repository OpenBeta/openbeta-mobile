package io.openbeta.features.map

import io.openbeta.data.map.MapSettingsRepository
import io.openbeta.data.settings.SettingsRepository
import io.openbeta.location.LocationService
import io.openbeta.notification.snackbar.SnackbarManager
import io.openbeta.ui.common.permissions.PermissionsService
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

internal val mapModule = module {

  singleOf<MapController>(::MapController)

  factory<CragMapUiModel> { parameters ->
    CragMapUiModel(
      navigator = parameters.get<CragMapNavigator>(),
      mapSettingsRepository = get<MapSettingsRepository>(),
      settingsRepository = get<SettingsRepository>(),
      snackbarManager = get<SnackbarManager>(),
      permissionsService = get<PermissionsService>(),
      mapController = get<MapController>(),
      locationService = get<LocationService>(),
    )
  }
}
