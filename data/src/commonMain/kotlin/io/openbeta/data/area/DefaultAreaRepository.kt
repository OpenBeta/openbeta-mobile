package io.openbeta.data.area

import io.openbeta.data.local.area.DownloadedArea
import io.openbeta.data.local.area.DownloadedAreasLocalDataSource
import io.openbeta.data.remote.BulkAreaQuery
import io.openbeta.data.remote.area.AreaRemoteDataSource
import io.openbeta.util.common.result.map
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import kotlin.coroutines.CoroutineContext

internal class DefaultAreaRepository(
  private val downloadedAreasDataSource: DownloadedAreasLocalDataSource,
  private val remoteDataSource: AreaRemoteDataSource,
  private val coroutineContext: CoroutineContext,
) : AreaRepository {

  override suspend fun isAreaDownloaded(
    id: String,
    ancestors: List<String>,
  ) = withContext(coroutineContext) {
    downloadedAreasDataSource.isAreaDownloaded(
      id = id,
      ancestors = ancestors,
    )
  }

  override fun isAreaDownloadedFlow(
    id: String,
    ancestors: List<String>,
  ) = downloadedAreasDataSource.isAreaDownloadedFlow(
    id = id,
    ancestors = ancestors,
  ).flowOn(coroutineContext)

  override suspend fun getArea(id: String) = withContext(coroutineContext) {
    remoteDataSource.getArea(id)
      .map { it.toDomainModel() }
  }

  override suspend fun downloadArea(
    id: String,
    ancestors: List<String>,
  ) = withContext(coroutineContext) {
    remoteDataSource.downloadArea(
      id = id,
      ancestors = ancestors,
    ).map { saveAreaToDownloadedAreasDatabase(it) }
  }

  private suspend fun saveAreaToDownloadedAreasDatabase(area: BulkAreaQuery.BulkArea) {
    val downloadedArea = DownloadedArea(
      id = area.areaFragment.uuid,
      name = area.areaFragment.areaName,
      path = area.areaFragment.pathTokens.filterNotNull(),
      ancestors = area.areaFragment.ancestors.filterNotNull(),
    )
    downloadedAreasDataSource.putDownloadedArea(downloadedArea)
  }
}
