package io.openbeta.data.media

import io.openbeta.util.common.result.Result
import kotlinx.io.RawSource

interface ImageUploadService {

  /**
   * Upload an image and associate it with a climb or area
   *
   * @param source [RawSource] of the image.
   * @param entityId The ID of the climb or area to tag.
   * @param entityType The type of entity (climb or area).
   * @return [Result] containing the uploaded media URL.
   */
  suspend fun uploadImage(
    source: RawSource,
    entityId: String,
    entityType: MediaEntityType,
  ): Result<Unit>
}
