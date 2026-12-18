package io.openbeta.data.remote.area

/**
 * Media in the cache.
 *
 * @property id Id of the media on the server.
 * @property mediaUrl Path of the image relative to the media server.
 * @property targetIds Ids of the areas and climbs the media is tagged in.
 */
data class CachedMedia(
  val id: String,
  val mediaUrl: String,
  val targetIds: Set<String>,
)
