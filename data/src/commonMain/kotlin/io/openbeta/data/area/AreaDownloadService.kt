package io.openbeta.data.area

import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

/**
 * Service for downloading areas so that they are available offline.
 */
interface AreaDownloadService {

  /**
   * Flow of whether an area is being downloaded.
   */
  val downloadInProgress: StateFlow<Boolean>

  /**
   * Flow of the results of finished downloads.
   */
  val downloadResults: Flow<ErrorOr<Unit>>

  /**
   * Downloads the area with the given [areaId], including its sub-areas and climbs, for offline use.
   *
   * @param ancestors Ids of the areas from the root area down to the area being downloaded.
   * @param areaId Id of the area to download.
   * @param includeImages True to also download the images of the area and its sub-areas and climbs.
   */
  fun downloadArea(
    ancestors: List<String>,
    areaId: String,
    includeImages: Boolean,
  )
}
