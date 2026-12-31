package io.openbeta.data.remote.media

import io.openbeta.util.common.result.ErrorOr

/**
 * Remote source for creating image objects.
 */
interface MediaRemoteDataSource {

  /**
   * Creates a new image object and tags it to the specified climb or area.
   *
   * @param userId User UUID.
   * @param url URL of the uploaded media.
   * @param entityId Entity ID (climb or area) to tag.
   * @param entityType Entity type (0 for climb, 1 for area).
   * @param description Plain text description of the image, or null if there is none.
   *
   * @return [ErrorOr] indicating whether the operation was successful.
   */
  suspend fun addImage(
    userId: String,
    url: String,
    entityId: String,
    entityType: Int,
    description: String?,
  ): ErrorOr<Unit>
}
