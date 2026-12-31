package io.openbeta.features.testfixtures

import io.openbeta.data.media.ImageUploadService
import io.openbeta.data.media.MediaEntityType
import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.io.RawSource

/**
 * [ImageUploadService] that records requested uploads without running them.
 */
class FakeImageUploadService : ImageUploadService {

  /**
   * Uploads that were requested, oldest first.
   */
  val uploads = mutableListOf<Upload>()

  /**
   * Profile images that were requested to be uploaded, oldest first.
   */
  val profileImageUploads = mutableListOf<RawSource>()

  override val uploadInProgress = MutableStateFlow(false)

  override val uploadResults = MutableSharedFlow<ErrorOr<Unit>>()

  override fun uploadImage(
    source: RawSource,
    entityId: String,
    entityType: MediaEntityType,
  ) {
    uploads += Upload(
      source = source,
      entityId = entityId,
      entityType = entityType,
    )
  }

  override fun uploadProfileImage(source: RawSource) {
    profileImageUploads += source
  }

  /**
   * Arguments of an [uploadImage] call.
   *
   * @property source Image to upload.
   * @property entityId Id of the area or climb the image is for.
   * @property entityType Whether the image is for an area or a climb.
   */
  data class Upload(
    val source: RawSource,
    val entityId: String,
    val entityType: MediaEntityType,
  )
}
