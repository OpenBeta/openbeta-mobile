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
   * Downloads [area], including its sub-areas and climbs, for offline use.
   *
   * @param includeImages True to also download the images of the area and its sub-areas and climbs.
   */
  fun downloadArea(
    area: Area,
    includeImages: Boolean,
  )
}
