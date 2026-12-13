package io.openbeta.data.area

/**
 * Service for downloading areas so that they are available offline.
 */
interface AreaDownloadService {

  /**
   * Downloads the area with the given [areaId], including its sub-areas and climbs, for offline use.
   *
   * @param ancestors Ids of the areas from the root area down to the area being downloaded.
   * @param areaId Id of the area to download.
   * @param includeImages True to also download the images of the area and its sub-areas and climbs.
   */
  suspend fun downloadArea(
    ancestors: List<String>,
    areaId: String,
    includeImages: Boolean,
  )
}
