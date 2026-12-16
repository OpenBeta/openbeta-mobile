package io.openbeta.data.climbfilter

import com.github.michaelbull.result.get
import com.github.michaelbull.result.map
import io.openbeta.data.local.climbfilter.ClimbFilterLocalDataSource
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
    .mapNotNull { result -> result.map { it?.toClimbFilter() ?: ClimbFilter() }.get() }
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
