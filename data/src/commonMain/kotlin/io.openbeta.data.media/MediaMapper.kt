package io.openbeta.data.media

import io.openbeta.data.remote.fragment.MediaFragment as RemoteMedia

private const val BaseUrl = "https://media.openbeta.io"

internal fun RemoteMedia.getMediaUrl() = "$BaseUrl$mediaUrl"
