package io.openbeta.data.testfixtures.local

import com.github.michaelbull.result.Ok
import io.openbeta.data.local.featureflag.FeatureFlagDataSource
import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/**
 * In-memory [FeatureFlagDataSource] that has no saved feature flags until they are set.
 */
class FakeFeatureFlagDataSource : FeatureFlagDataSource {

  private val savedFeatureFlags = MutableStateFlow(emptyMap<String, Boolean>())
  private val savedFeatureFlagsUnlocked = MutableStateFlow(false)

  /**
   * Error thrown by every write while set.
   */
  var writeError: Throwable? = null

  override val featureFlagsUnlocked = savedFeatureFlagsUnlocked

  override fun featureFlags(names: List<String>) = savedFeatureFlags
    .map { featureFlags -> featureFlags.filterKeys { it in names } }

  override suspend fun enable(name: String): ErrorOr<Unit> {
    writeError?.let { throw it }
    savedFeatureFlags.value += name to true
    return Ok(Unit)
  }

  override suspend fun disable(name: String): ErrorOr<Unit> {
    writeError?.let { throw it }
    savedFeatureFlags.value += name to false
    return Ok(Unit)
  }

  override suspend fun unlockFeatureFlags(): ErrorOr<Unit> {
    writeError?.let { throw it }
    savedFeatureFlagsUnlocked.value = true
    return Ok(Unit)
  }
}
