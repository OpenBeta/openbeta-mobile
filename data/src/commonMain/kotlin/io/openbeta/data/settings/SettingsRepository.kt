package io.openbeta.data.settings

import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.flow.StateFlow

/**
 * Repository to access and modify local user settings.
 */
interface SettingsRepository {

  /**
   * [StateFlow] of current [Theme].
   */
  val theme: StateFlow<Theme>

  /**
   * [StateFlow] of dynamic color scheme enablement value.
   */
  val dynamicColorSchemeEnabled: StateFlow<Boolean>

  /**
   * Updates the current theme with the value of [theme].
   *
   * @return an [ErrorOr] indicating whether the operation was successful.
   */
  suspend fun setTheme(theme: Theme): ErrorOr<Unit>

  /**
   * Enables or disables dynamic color scheme based on the value of [enabled].
   *
   * @return an [ErrorOr] indicating whether the operation was successful.
   */
  suspend fun setDynamicColorSchemeEnabled(enabled: Boolean): ErrorOr<Unit>
}
