package io.openbeta.data.media

import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.io.RawSource

/**
 * Service for uploading images of climbs and areas, and profile images.
 */
interface ImageUploadService {

  /**
   * Flow of whether an image is being uploaded.
   */
  val uploadInProgress: StateFlow<Boolean>

  /**
   * Flow of the results of finished uploads.
   */
  val uploadResults: Flow<ErrorOr<Unit>>

  /**
   * Upload an image and associate it with a climb or area.
   *
   * @param source [RawSource] of the image.
   * @param entityId The ID of the climb or area to tag.
   * @param entityType The type of entity (climb or area).
   * @param description Plain text description of the image, or null if there is none.
   */
  fun uploadImage(
    source: RawSource,
    entityId: String,
    entityType: MediaEntityType,
    description: String?,
  )

  /**
   * Upload an image and set it as the profile image of the signed in user.
   *
   * @param source [RawSource] of the image.
   */
  fun uploadProfileImage(source: RawSource)
}
