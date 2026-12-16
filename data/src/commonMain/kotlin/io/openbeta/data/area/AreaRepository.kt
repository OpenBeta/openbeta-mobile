package io.openbeta.data.area

import io.openbeta.data.media.Image
import io.openbeta.data.paging.PageSource
import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.flow.Flow

/**
 * Repository for fetching and editing [Area]s.
 */
interface AreaRepository {

  /**
   * @return a [Flow] of the [Area] with the given [id].
   */
  fun getArea(id: String): Flow<ErrorOr<Area>>

  /**
   * @return a [PageSource] of the images of the area with the given [areaId].
   */
  fun getImages(areaId: String): PageSource<String, Image>

  /**
   * Sets the general description of the area with the given [id] to [description].
   *
   * @return an [ErrorOr] indicating whether the operation was successful.
   */
  suspend fun updateAreaDescription(
    id: String,
    description: String,
  ): ErrorOr<Unit>

  /**
   * Sets the location description of the area with the given [id] to [location]. This is the free text
   * describing where the area is, not its coordinates.
   *
   * @return an [ErrorOr] indicating whether the operation was successful.
   */
  suspend fun updateAreaLocation(
    id: String,
    location: String,
  ): ErrorOr<Unit>
}
