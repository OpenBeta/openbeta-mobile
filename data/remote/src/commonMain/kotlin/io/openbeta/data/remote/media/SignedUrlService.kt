package io.openbeta.data.remote.media

import io.openbeta.util.common.result.Result

interface SignedUrlService {

  suspend fun getSignedUrl(): Result<String>
}
