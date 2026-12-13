package io.openbeta.data.bookmark

import io.openbeta.data.climb.Type

/**
 * An area or climb the user has bookmarked.
 */
sealed interface Bookmark {

  /**
   * A bookmarked area.
   *
   * @property id Id of the bookmarked area.
   * @property name Display name of the area.
   * @property path Names of the areas from the root area down to the bookmarked area.
   */
  data class AreaBookmark(
    val id: String,
    val name: String,
    val path: List<String>,
  ) : Bookmark {

    /**
     * [path] without the root area, formatted for display.
     */
    val pathText = path.drop(1).joinToString(" / ")
  }

  /**
   * A bookmarked climb.
   *
   * @property id Id of the bookmarked climb.
   * @property name Display name of the climb.
   * @property path Names of the areas from the root area down to the area the climb is in.
   * @property grade Display grade of the climb.
   * @property types Disciplines the climb can be climbed in.
   */
  data class ClimbBookmark(
    val id: String,
    val name: String,
    val path: List<String>,
    val grade: String?,
    val types: List<Type>,
  ) : Bookmark {

    /**
     * [path] without the root area, formatted for display.
     */
    val pathText = path.drop(1).joinToString(" / ")
  }
}
