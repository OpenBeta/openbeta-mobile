package io.openbeta.data.featureflag

import io.openbeta.featureflags.FeatureFlag
import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.flow.StateFlow

/**
 * Repository to access and toggle [FeatureFlag]s.
 */
interface FeatureFlagRepository {

  /**
   * [StateFlow] of whether each [FeatureFlag] is enabled.
   */
  val featureFlags: StateFlow<Map<FeatureFlag, Boolean>>

  /**
   * [StateFlow] of whether the feature flags menu is unlocked.
   */
  val featureFlagsUnlocked: StateFlow<Boolean>

  /**
   * Whether [flag] is enabled.
   */
  fun isFlagEnabled(flag: FeatureFlag): Boolean

  /**
   * Enables [featureFlag].
   *
   * @return an [ErrorOr] indicating whether the operation was successful.
   */
  suspend fun enable(featureFlag: FeatureFlag): ErrorOr<Unit>

  /**
   * Disables [featureFlag].
   *
   * @return an [ErrorOr] indicating whether the operation was successful.
   */
  suspend fun disable(featureFlag: FeatureFlag): ErrorOr<Unit>

  /**
   * Unlocks the feature flags menu.
   *
   * @return an [ErrorOr] indicating whether the operation was successful.
   */
  suspend fun unlockFeatureFlags(): ErrorOr<Unit>
}
