package io.openbeta.data.media

import kotlinx.io.RawSource

/**
 * Service for uploading images of climbs and areas.
 */
interface ImageUploadService {

  /**
   * Upload an image and associate it with a climb or area.
   *
   * @param source [RawSource] of the image.
   * @param entityId The ID of the climb or area to tag.
   * @param entityType The type of entity (climb or area).
   */
  suspend fun uploadImage(
    source: RawSource,
    entityId: String,
    entityType: MediaEntityType,
  )
}
