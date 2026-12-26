package io.openbeta.features.testfixtures

import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.openbeta.data.area.AreaDownloadService
import io.openbeta.data.area.DownloadedArea
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/**
 * [AreaDownloadService] that starts with [initialDownloadedAreas] and records requested downloads without running them.
 */
class FakeAreaDownloadService(
  initialDownloadedAreas: List<DownloadedArea> = emptyList(),
) : AreaDownloadService {

  private val savedAreas = MutableStateFlow(initialDownloadedAreas)

  /**
   * Downloads that were requested, oldest first.
   */
  val downloadRequests = mutableListOf<DownloadRequest>()

  /**
   * Error emitted by every read while set.
   */
  var readError: Error? = null

  /**
   * Error returned by every removal while set.
   */
  var removeError: Error? = null

  override val downloadInProgress = MutableStateFlow(false)

  override val downloadingAreaIds = MutableStateFlow(emptySet<String>())

  override val downloadResults = MutableSharedFlow<ErrorOr<Unit>>()

  override val downloadedAreas: Flow<ErrorOr<List<DownloadedArea>>> = read { it }

  override fun isAreaDownloaded(ancestorIds: List<String>): Flow<ErrorOr<Boolean>> = read { areas ->
    areas.any { it.id in ancestorIds }
  }

  override fun downloadArea(
    id: String,
    ancestorIds: List<String>,
    includeImages: Boolean,
  ) {
    downloadRequests += DownloadRequest(
      id = id,
      ancestorIds = ancestorIds,
      includeImages = includeImages,
    )
  }

  override suspend fun removeDownloadedArea(id: String): ErrorOr<Unit> {
    removeError?.let { return Err(it) }
    savedAreas.value = savedAreas.value.filterNot { it.id == id }
    return Ok(Unit)
  }

  private fun <T> read(transform: (List<DownloadedArea>) -> T): Flow<ErrorOr<T>> = savedAreas.map { areas ->
    readError?.let { Err(it) } ?: Ok(transform(areas))
  }

  /**
   * Arguments of a [downloadArea] call.
   *
   * @property id Id of the area to download.
   * @property ancestorIds Ids of the area and every area above it.
   * @property includeImages Whether images are downloaded too.
   */
  data class DownloadRequest(
    val id: String,
    val ancestorIds: List<String>,
    val includeImages: Boolean,
  )
}
