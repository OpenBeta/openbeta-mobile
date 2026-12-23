package io.openbeta.features.testfixtures

import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.openbeta.data.featureflag.FeatureFlagRepository
import io.openbeta.featureflags.FeatureFlag
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.flow.MutableStateFlow

/**
 * In-memory [FeatureFlagRepository].
 */
class FakeFeatureFlagRepository : FeatureFlagRepository {

  /**
   * Error returned by every write while set.
   */
  var writeError: Error? = null

  override val featureFlags = MutableStateFlow(emptyMap<FeatureFlag, Boolean>())

  override val featureFlagsUnlocked = MutableStateFlow(false)

  override fun isFlagEnabled(flag: FeatureFlag): Boolean = featureFlags.value[flag] ?: flag.defaultValue

  override suspend fun enable(featureFlag: FeatureFlag): ErrorOr<Unit> = write {
    featureFlags.value += featureFlag to true
  }

  override suspend fun disable(featureFlag: FeatureFlag): ErrorOr<Unit> = write {
    featureFlags.value += featureFlag to false
  }

  override suspend fun unlockFeatureFlags(): ErrorOr<Unit> = write {
    featureFlagsUnlocked.value = true
  }

  private fun write(block: () -> Unit): ErrorOr<Unit> {
    writeError?.let { return Err(it) }
    block()
    return Ok(Unit)
  }
}
