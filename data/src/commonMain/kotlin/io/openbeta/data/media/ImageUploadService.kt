package io.openbeta.data.media

import io.openbeta.util.common.result.Result
import kotlinx.io.RawSource

interface ImageUploadService {

  suspend fun uploadImage(source: RawSource): Result<Unit>
}
