package io.openbeta.data.local.download

import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.flow.Flow

/**
 * Local storage for areas downloaded for offline use and the sub-areas and climbs downloaded with them.
 */
interface DownloadedAreaLocalDataSource {

  /**
   * Flow of all downloaded areas that were not downloaded as part of an area above them.
   */
  val downloadedAreas: Flow<ErrorOr<List<DownloadedArea>>>

  /**
   * Flow of whether any of the areas with the given [ids] is downloaded.
   */
  fun isAnyAreaDownloaded(ids: List<String>): Flow<ErrorOr<Boolean>>

  /**
   * Saves a download of an area, replacing everything previously downloaded for the area, including sub-areas and
   * climbs that are not in the new download.
   *
   * @param downloadedAreas The downloaded area and its sub-areas.
   * @param downloadedClimbs The climbs in the downloaded area and its sub-areas.
   *
   * @return an [ErrorOr] indicating whether the operation was successful.
   */
  suspend fun putDownload(
    downloadedAreas: List<DownloadedArea>,
    downloadedClimbs: List<DownloadedClimb>,
  ): ErrorOr<Unit>

  /**
   * Deletes the downloaded area with the given [id] and the sub-areas and climbs downloaded with it.
   *
   * @return an [ErrorOr] indicating whether the operation was successful.
   */
  suspend fun deleteDownloadedArea(id: String): ErrorOr<Unit>

  /**
   * @return an [ErrorOr] with the [ids] of the downloaded areas and climbs.
   */
  suspend fun getDownloadedIds(ids: List<String>): ErrorOr<Set<String>>

  /**
   * Searches the downloaded areas and their sub-areas for areas with names that contain [query].
   *
   * @return an [ErrorOr] with the matching areas sorted by name.
   */
  suspend fun searchDownloadedAreas(query: String): ErrorOr<List<DownloadedArea>>

  /**
   * Searches the downloaded climbs for climbs with names that contain [query].
   *
   * @return an [ErrorOr] with the matching climbs sorted by name.
   */
  suspend fun searchDownloadedClimbs(query: String): ErrorOr<List<DownloadedClimb>>
}
