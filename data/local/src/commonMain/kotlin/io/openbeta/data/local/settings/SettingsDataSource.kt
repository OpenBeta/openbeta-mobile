package io.openbeta.data.local.settings

import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.flow.Flow

/**
 * Data source for locally stored user settings.
 */
interface SettingsDataSource {

  /**
   * Flow of current theme.
   */
  val theme: Flow<String>

  /**
   * Flow of enablement value for dynamic color scheme.
   */
  val dynamicColorSchemeEnabled: Flow<Boolean>

  /**
   * Flow of the unit lengths are shown in.
   */
  val lengthUnit: Flow<String>

  /**
   * Updates the theme.
   *
   * @return an [ErrorOr] indicating whether the operation was successful.
   */
  suspend fun setTheme(theme: String): ErrorOr<Unit>

  /**
   * Enables or disables dynamic color scheme.
   *
   * @return an [ErrorOr] indicating whether the operation was successful.
   */
  suspend fun setDynamicColorSchemeEnabled(enabled: Boolean): ErrorOr<Unit>

  /**
   * Updates the unit lengths are shown in.
   *
   * @return an [ErrorOr] indicating whether the operation was successful.
   */
  suspend fun setLengthUnit(lengthUnit: String): ErrorOr<Unit>
}
