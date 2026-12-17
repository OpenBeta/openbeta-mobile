package io.openbeta.data.local.download

import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.flow.Flow

/**
 * Local storage for areas downloaded for offline use.
 */
interface DownloadedAreaLocalDataSource {

  /**
   * Flow of all downloaded areas.
   */
  val downloadedAreas: Flow<ErrorOr<List<DownloadedArea>>>

  /**
   * Flow of whether any of the areas with the given [ids] is downloaded.
   */
  fun isAnyAreaDownloaded(ids: List<String>): Flow<ErrorOr<Boolean>>

  /**
   * Saves [downloadedArea], replacing any existing entry for the same area.
   *
   * @return an [ErrorOr] indicating whether the operation was successful.
   */
  suspend fun putDownloadedArea(downloadedArea: DownloadedArea): ErrorOr<Unit>

  /**
   * Deletes the downloaded area with the given [id].
   *
   * @return an [ErrorOr] indicating whether the operation was successful.
   */
  suspend fun deleteDownloadedArea(id: String): ErrorOr<Unit>
}
