package io.openbeta.data.map

import com.github.michaelbull.result.Err
import io.openbeta.data.local.map.MapSettingsDataSource
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.log.log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted.Companion.Eagerly
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.withContext
import okio.IOException
import kotlin.coroutines.CoroutineContext

internal class DefaultMapSettingsRepository(
  private val dataSource: MapSettingsDataSource,
  private val coroutineContext: CoroutineContext,
) : MapSettingsRepository {

  // This repository is a singleton that lives for the duration of the app so there is no need to cancel this scope.
  private val coroutineScope = CoroutineScope(coroutineContext)

  override val satelliteEnabled = dataSource.satelliteEnabled
    .stateIn(
      scope = coroutineScope,
      started = Eagerly,
      initialValue = false,
    )

  override val areaOutlineEnabled = dataSource.areaOutlineEnabled
    .stateIn(
      scope = coroutineScope,
      started = Eagerly,
      initialValue = true,
    )

  override suspend fun setSatelliteEnabled(enabled: Boolean) = withContext(coroutineContext) {
    try {
      dataSource.setSatelliteEnabled(enabled)
    } catch (e: IOException) {
      log.e(e) { "Error setting satellite enabled: $enabled" }

      Err(Error.DbError.WriteError)
    }
  }

  override suspend fun setAreaOutlineEnabled(enabled: Boolean) = withContext(coroutineContext) {
    try {
      dataSource.setAreaOutlineEnabled(enabled)
    } catch (e: IOException) {
      log.e(e) { "Error setting area outline enabled: $enabled" }

      Err(Error.DbError.WriteError)
    }
  }
}
