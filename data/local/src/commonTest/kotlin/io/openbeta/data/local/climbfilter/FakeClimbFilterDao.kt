package io.openbeta.data.local.climbfilter

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

internal class FakeClimbFilterDao : ClimbFilterDao {

  private val climbFilter = MutableStateFlow<ClimbFilter?>(null)

  var error: Throwable? = null

  override fun getClimbFilter() = climbFilter.map { climbFilter ->
    error?.let { throw it }
    climbFilter
  }

  override suspend fun putClimbFilter(climbFilter: ClimbFilter) {
    error?.let { throw it }
    this.climbFilter.value = climbFilter
  }

  override suspend fun deleteClimbFilter() {
    error?.let { throw it }
    climbFilter.value = null
  }
}
