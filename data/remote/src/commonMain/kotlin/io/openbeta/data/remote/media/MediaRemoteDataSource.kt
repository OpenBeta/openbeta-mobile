package io.openbeta.data.remote.media

import io.openbeta.data.remote.fragment.MediaFragment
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
   *
   * @return an [ErrorOr] with the created image object.
   */
  suspend fun addImage(
    userId: String,
    url: String,
    entityId: String,
    entityType: Int,
  ): ErrorOr<MediaFragment>
}
