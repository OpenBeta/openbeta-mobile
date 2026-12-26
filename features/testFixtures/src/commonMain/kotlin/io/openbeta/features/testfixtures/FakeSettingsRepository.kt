package io.openbeta.features.testfixtures

import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.openbeta.data.settings.LengthUnit
import io.openbeta.data.settings.SettingsRepository
import io.openbeta.data.settings.Theme
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.flow.MutableStateFlow

/**
 * In-memory [SettingsRepository].
 */
class FakeSettingsRepository : SettingsRepository {

  /**
   * Error returned by every write while set.
   */
  var writeError: Error? = null

  override val theme = MutableStateFlow(Theme.System)

  override val dynamicColorSchemeEnabled = MutableStateFlow(false)

  override val lengthUnit = MutableStateFlow(LengthUnit.Meters)

  override suspend fun setTheme(theme: Theme): ErrorOr<Unit> {
    writeError?.let { return Err(it) }
    this.theme.value = theme
    return Ok(Unit)
  }

  override suspend fun setDynamicColorSchemeEnabled(enabled: Boolean): ErrorOr<Unit> {
    writeError?.let { return Err(it) }
    dynamicColorSchemeEnabled.value = enabled
    return Ok(Unit)
  }

  override suspend fun setLengthUnit(lengthUnit: LengthUnit): ErrorOr<Unit> {
    writeError?.let { return Err(it) }
    this.lengthUnit.value = lengthUnit
    return Ok(Unit)
  }
}
