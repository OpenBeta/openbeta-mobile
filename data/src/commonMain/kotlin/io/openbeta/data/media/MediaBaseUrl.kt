package io.openbeta.data.media

/**
 * Base url that relative image urls returned by the api are resolved against.
 */
const val MEDIA_BASE_URL = "https://media.openbeta.io"

/**
 * @return the absolute url of an avatar. Avatars uploaded to OpenBeta are relative to [MEDIA_BASE_URL], but others are
 * already absolute, such as Gravatar images.
 */
internal fun String.toAvatarUrl() = if (startsWith("/")) "$MEDIA_BASE_URL$this" else this
