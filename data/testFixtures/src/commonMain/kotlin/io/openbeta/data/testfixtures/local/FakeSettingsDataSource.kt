package io.openbeta.data.testfixtures.local

import com.github.michaelbull.result.Ok
import io.openbeta.data.local.settings.SettingsDataSource
import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filterNotNull

/**
 * In-memory [SettingsDataSource] that has no saved settings until they are set.
 */
class FakeSettingsDataSource : SettingsDataSource {

  private val savedTheme = MutableStateFlow<String?>(null)
  private val savedDynamicColorSchemeEnabled = MutableStateFlow<Boolean?>(null)
  private val savedLengthUnit = MutableStateFlow<String?>(null)

  /**
   * Error thrown by every write while set.
   */
  var writeError: Throwable? = null

  override val theme = savedTheme.filterNotNull()

  override val dynamicColorSchemeEnabled = savedDynamicColorSchemeEnabled.filterNotNull()

  override val lengthUnit = savedLengthUnit.filterNotNull()

  override suspend fun setTheme(theme: String): ErrorOr<Unit> {
    writeError?.let { throw it }
    savedTheme.value = theme
    return Ok(Unit)
  }

  override suspend fun setDynamicColorSchemeEnabled(enabled: Boolean): ErrorOr<Unit> {
    writeError?.let { throw it }
    savedDynamicColorSchemeEnabled.value = enabled
    return Ok(Unit)
  }

  override suspend fun setLengthUnit(lengthUnit: String): ErrorOr<Unit> {
    writeError?.let { throw it }
    savedLengthUnit.value = lengthUnit
    return Ok(Unit)
  }
}
