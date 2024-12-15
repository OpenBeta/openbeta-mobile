package io.openbeta.data.climbfilter

import io.openbeta.data.local.climbfilter.ClimbFilterLocalDataSource
import io.openbeta.util.common.result.getOrNull
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.withContext
import kotlin.coroutines.CoroutineContext

internal class DefaultClimbFilterRepository(
  private val localDataSource: ClimbFilterLocalDataSource,
  private val coroutineContext: CoroutineContext,
) : ClimbFilterRepository {

  private val coroutineScope = CoroutineScope(coroutineContext)

  override val climbFilter = localDataSource.climbFilter
    .flowOn(coroutineContext)
    .mapNotNull { it.getOrNull()?.toClimbFilter() }
    .stateIn(
      initialValue = ClimbFilter(),
      scope = coroutineScope,
      started = SharingStarted.Eagerly,
    )

  override suspend fun saveClimbFilter(climbFilter: ClimbFilter) = withContext(coroutineContext) {
    localDataSource.setClimbFilter(climbFilter.toLocalClimbFilter())
  }

  override suspend fun deleteClimbFilter() = withContext(coroutineContext) {
    localDataSource.deleteClimbFilter()
  }
}
