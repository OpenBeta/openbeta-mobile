package io.openbeta.data.area

import com.github.michaelbull.result.Ok
import com.github.michaelbull.result.andThen
import com.github.michaelbull.result.map
import io.openbeta.data.local.download.DownloadedAreaLocalDataSource
import io.openbeta.data.media.MEDIA_BASE_URL
import io.openbeta.data.remote.area.AreaRemoteDataSource
import io.openbeta.data.remote.media.ImageDownloadService
import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.coroutines.CoroutineContext
import kotlin.time.Clock

// Refreshing a download replaces its database row, so the database order is not stable
private val downloadOrder = compareBy<DownloadedArea>(
  { area -> area.pathText.lowercase() },
  { area -> area.id },
)

internal class DefaultAreaDownloadService(
  private val areaRemoteDataSource: AreaRemoteDataSource,
  private val downloadedAreaLocalDataSource: DownloadedAreaLocalDataSource,
  private val imageDownloadService: ImageDownloadService,
  private val coroutineContext: CoroutineContext,
  private val clock: Clock,
) : AreaDownloadService {

  private val coroutineScope = CoroutineScope(SupervisorJob() + coroutineContext)
  private val downloadingAreaIdList = MutableStateFlow(emptyList<String>())

  override val downloadInProgress = downloadingAreaIdList
    .map { ids -> ids.isNotEmpty() }
    .stateIn(
      scope = coroutineScope,
      started = SharingStarted.Eagerly,
      initialValue = false,
    )

  override val downloadingAreaIds = downloadingAreaIdList
    .map { ids -> ids.toSet() }
    .stateIn(
      scope = coroutineScope,
      started = SharingStarted.Eagerly,
      initialValue = emptySet(),
    )

  override val downloadResults = MutableSharedFlow<ErrorOr<Unit>>()

  override val downloadedAreas = downloadedAreaLocalDataSource.downloadedAreas
    .map { result ->
      result.map { downloadedAreas -> downloadedAreas.map { it.toDomainModel() }.sortedWith(downloadOrder) }
    }
    .flowOn(coroutineContext)

  override fun isAreaDownloaded(ancestorIds: List<String>) = downloadedAreaLocalDataSource
    .isAnyAreaDownloaded(ancestorIds)
    .flowOn(coroutineContext)

  override fun downloadArea(
    id: String,
    ancestorIds: List<String>,
    includeImages: Boolean,
  ) {
    downloadingAreaIdList.update { ids -> ids + id }

    coroutineScope.launch {
      val result = areaRemoteDataSource.downloadArea(ancestorIds)
        .andThen { bulkAreas ->
          if (includeImages) {
            downloadImages(
              ancestors = ancestorIds,
              areaId = id,
            ).map { bulkAreas }
          } else {
            Ok(bulkAreas)
          }
        }
        .andThen { bulkAreas ->
          val lastUpdated = clock.now().toEpochMilliseconds()
          downloadedAreaLocalDataSource.putDownload(
            downloadedAreas = bulkAreas.map { bulkArea ->
              bulkArea.toDownloadedArea(
                includesImages = includeImages,
                lastUpdated = lastUpdated,
              )
            },
            downloadedClimbs = bulkAreas.flatMap { it.toDownloadedClimbs() },
          )
        }
      downloadingAreaIdList.update { ids -> ids - id }
      downloadResults.emit(result)
    }
  }

  private suspend fun downloadImages(
    ancestors: List<String>,
    areaId: String,
  ) = areaRemoteDataSource.downloadAreaMediaMetadata(
    ancestors = ancestors,
    areaId = areaId,
  ).map { mediaList ->
    val urls = mediaList.map { media -> "$MEDIA_BASE_URL${media.mediaFragment.mediaUrl}" }
    imageDownloadService.download(urls)
  }

  override suspend fun removeDownloadedArea(id: String) = withContext(coroutineContext) {
    val media = areaRemoteDataSource.getCachedAreaMedia(id)
    val targetIds = media.flatMap { medium -> medium.targetIds }.distinct()
    downloadedAreaLocalDataSource.deleteDownloadedArea(id)
      .andThen { downloadedAreaLocalDataSource.getDownloadedIds(targetIds) }
      .map { downloadedIds ->
        val orphanedMedia = media.filter { medium -> medium.targetIds.none { targetId -> targetId in downloadedIds } }
        areaRemoteDataSource.removeCachedArea(
          id = id,
          mediaIds = orphanedMedia.map { it.id },
        )
        imageDownloadService.remove(orphanedMedia.map { medium -> "$MEDIA_BASE_URL${medium.mediaUrl}" })
      }
  }
}
