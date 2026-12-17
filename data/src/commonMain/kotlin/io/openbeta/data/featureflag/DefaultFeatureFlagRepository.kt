package io.openbeta.data.featureflag

import com.github.michaelbull.result.Err
import io.openbeta.data.local.featureflag.FeatureFlagDataSource
import io.openbeta.featureflags.FeatureFlag
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted.Companion.Eagerly
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.withContext
import okio.IOException
import kotlin.coroutines.CoroutineContext

internal class DefaultFeatureFlagRepository(
  private val dataSource: FeatureFlagDataSource,
  private val coroutineContext: CoroutineContext,
) : FeatureFlagRepository {

  // This repository is a singleton that lives for the duration of the app so there is no need to cancel this scope.
  private val coroutineScope = CoroutineScope(coroutineContext)

  override val featureFlags = dataSource.featureFlags(FeatureFlag.entries.map { it.name })
    .map { savedFeatureFlags ->
      FeatureFlag.entries.associateWith { savedFeatureFlags[it.name] ?: it.defaultValue }
    }
    .stateIn(
      scope = coroutineScope,
      started = Eagerly,
      initialValue = FeatureFlag.entries.associateWith { it.defaultValue },
    )

  override fun isFlagEnabled(flag: FeatureFlag) = featureFlags.value.getValue(flag)

  override suspend fun enable(featureFlag: FeatureFlag) = write(featureFlag) {
    dataSource.enable(featureFlag.name)
  }

  override suspend fun disable(featureFlag: FeatureFlag) = write(featureFlag) {
    dataSource.disable(featureFlag.name)
  }

  private suspend fun write(
    featureFlag: FeatureFlag,
    block: suspend () -> ErrorOr<Unit>,
  ) = withContext(coroutineContext) {
    try {
      block()
    } catch (e: IOException) {
      log.e(e) { "Error updating feature flag $featureFlag" }

      Err(Error.DbError.WriteError)
    }
  }
}
