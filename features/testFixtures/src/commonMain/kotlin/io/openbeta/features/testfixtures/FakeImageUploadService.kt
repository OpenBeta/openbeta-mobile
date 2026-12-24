package io.openbeta.features.testfixtures

import io.openbeta.data.media.ImageUploadService
import io.openbeta.data.media.MediaEntityType
import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.io.RawSource

/**
 * [ImageUploadService] that records requested uploads without running them.
 */
class FakeImageUploadService : ImageUploadService {

  /**
   * Uploads that were requested, oldest first.
   */
  val uploads = mutableListOf<Upload>()

  override val uploadInProgress = MutableStateFlow(false)

  override val uploadResults: Flow<ErrorOr<Unit>> = emptyFlow()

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
