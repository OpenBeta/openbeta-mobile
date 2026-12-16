package io.openbeta.data.media

import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.io.RawSource

class FakeImageUploadService : ImageUploadService {

  override val uploadInProgress = MutableStateFlow(false)

  override val uploadResults = MutableSharedFlow<ErrorOr<Image>>()

  override fun uploadImage(
    source: RawSource,
    entityId: String,
    entityType: MediaEntityType,
  ) = Unit
}
