package io.openbeta.data.remote.media

import io.openbeta.util.common.result.Result

interface MediaRemoteDataSource {

  /**
   * Creates a new image object and tags it to the specified climb or area.
   *
   * @param userId User UUID.
   * @param url URL of the uploaded media.
   * @param entityId Entity ID (climb or area) to tag.
   * @param entityType Entity type (0 for climb, 1 for area).
   *
   * @return [Result] indicating whether the operation was successful.
   */
  suspend fun addImage(
    userId: String,
    url: String,
    entityId: String,
    entityType: Int,
  ): Result<Unit>
}
