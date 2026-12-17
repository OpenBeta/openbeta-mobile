package io.openbeta.data.local.featureflag

import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.flow.Flow

/**
 * Local storage for feature flag values.
 */
interface FeatureFlagDataSource {

  /**
   * Flow of whether the feature flags menu is unlocked.
   */
  val featureFlagsUnlocked: Flow<Boolean>

  /**
   * Flow of saved values of the feature flags called [names], keyed by name.
   */
  fun featureFlags(names: List<String>): Flow<Map<String, Boolean>>

  /**
   * Enables the feature flag called [name].
   *
   * @return an [ErrorOr] indicating whether the operation was successful.
   */
  suspend fun enable(name: String): ErrorOr<Unit>

  /**
   * Disables the feature flag called [name].
   *
   * @return an [ErrorOr] indicating whether the operation was successful.
   */
  suspend fun disable(name: String): ErrorOr<Unit>

  /**
   * Unlocks the feature flags menu.
   *
   * @return an [ErrorOr] indicating whether the operation was successful.
   */
  suspend fun unlockFeatureFlags(): ErrorOr<Unit>
}
