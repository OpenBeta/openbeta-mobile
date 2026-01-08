package io.openbeta.data.media

/**
 * Represents the type of entity that media can be tagged to.
 */
enum class MediaEntityType {
  /**
   * Media is tagged to a climbing route.
   */
  Climb,

  /**
   * Media is tagged to a climbing area .
   */
  Area,
}

/**
 * Maps [MediaEntityType] to the GraphQL API integer value
 * 0 = climb, 1 = area.
 */
internal fun MediaEntityType.toApiValue() = when (this) {
  MediaEntityType.Climb -> 0
  MediaEntityType.Area -> 1
}
