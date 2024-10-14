package io.openbeta.data.media

import io.openbeta.data.remote.fragment.MediaFragment as RemoteMedia

private const val BASE_URL = "https://media.openbeta.io"

internal fun RemoteMedia.getMediaUrl() = "$BASE_URL$mediaUrl"
