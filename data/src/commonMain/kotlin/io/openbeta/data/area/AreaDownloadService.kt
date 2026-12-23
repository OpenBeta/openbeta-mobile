package io.openbeta.data.area

import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

/**
 * Maximum number of climbs an area can have, including the climbs in its sub-areas, to be offered for download.
 */
const val MAX_DOWNLOAD_CLIMB_COUNT = 7_500

/**
 * Service for downloading areas so that they are available offline.
 */
interface AreaDownloadService {

  /**
   * Flow of whether an area is being downloaded.
   */
  val downloadInProgress: StateFlow<Boolean>

  /**
   * Flow of the ids of the areas being downloaded.
   */
  val downloadingAreaIds: StateFlow<Set<String>>

  /**
   * Flow of the results of finished downloads.
   */
  val downloadResults: Flow<ErrorOr<Unit>>

  /**
   * Flow of all downloaded areas, sorted alphabetically by path.
   */
  val downloadedAreas: Flow<ErrorOr<List<DownloadedArea>>>

  /**
   * Flow of whether the area at the end of [ancestorIds] is downloaded, either on its own or as part of an
   * area above it.
   *
   * @param ancestorIds Ids of the areas from the root area down to the area.
   */
  fun isAreaDownloaded(ancestorIds: List<String>): Flow<ErrorOr<Boolean>>

  /**
   * Downloads the latest version of an area, including its sub-areas and climbs, for offline use. Replaces any existing
   * download of the area, which is kept if the new download fails.
   *
   * @param id Id of the area.
   * @param ancestorIds Ids of the areas from the root area down to the area.
   * @param includeImages True to also download the images of the area and its sub-areas and climbs.
   */
  fun downloadArea(
    id: String,
    ancestorIds: List<String>,
    includeImages: Boolean,
  )

  /**
   * Removes the area with the given [id] from the downloaded areas.
   *
   * @return an [ErrorOr] indicating whether the operation was successful.
   */
  suspend fun removeDownloadedArea(id: String): ErrorOr<Unit>
}
