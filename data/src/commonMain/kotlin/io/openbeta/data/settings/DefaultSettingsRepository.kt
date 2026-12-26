package io.openbeta.data.settings

import com.github.michaelbull.result.Err
import io.openbeta.data.local.settings.SettingsDataSource
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.log.log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted.Companion.Eagerly
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.withContext
import okio.IOException
import kotlin.coroutines.CoroutineContext

internal class DefaultSettingsRepository(
  private val dataSource: SettingsDataSource,
  private val coroutineContext: CoroutineContext,
  private val dynamicColorSchemeSupported: Boolean,
) : SettingsRepository {

  // This repository is a singleton that lives for the duration of the app so there is no need to cancel this scope.
  private val coroutineScope = CoroutineScope(coroutineContext)

  override val theme = dataSource.theme
    .map { Theme.valueOf(it) }
    .stateIn(
      scope = coroutineScope,
      started = Eagerly,
      initialValue = Theme.System,
    )

  override val dynamicColorSchemeEnabled = dataSource.dynamicColorSchemeEnabled
    .stateIn(
      scope = coroutineScope,
      started = Eagerly,
      initialValue = false,
    )

  override val lengthUnit = dataSource.lengthUnit
    .map { LengthUnit.valueOf(it) }
    .stateIn(
      scope = coroutineScope,
      started = Eagerly,
      initialValue = LengthUnit.Meters,
    )

  override suspend fun setTheme(theme: Theme) = withContext(coroutineContext) {
    try {
      dataSource.setTheme(theme.name)
    } catch (e: IOException) {
      log.e(e) { "Error updating theme $theme" }

      Err(Error.DbError.WriteError)
    }
  }

  override suspend fun setDynamicColorSchemeEnabled(enabled: Boolean) = withContext(coroutineContext) {
    check(dynamicColorSchemeSupported) { "Dynamic color scheme is not supported!" }

    try {
      dataSource.setDynamicColorSchemeEnabled(enabled)
    } catch (e: IOException) {
      log.e(e) { "Error setting dynamic color scheme enabled: $enabled" }

      Err(Error.DbError.WriteError)
    }
  }

  override suspend fun setLengthUnit(lengthUnit: LengthUnit) = withContext(coroutineContext) {
    try {
      dataSource.setLengthUnit(lengthUnit.name)
    } catch (e: IOException) {
      log.e(e) { "Error updating length unit $lengthUnit" }

      Err(Error.DbError.WriteError)
    }
  }
}
