package io.openbeta.data.search

/**
 * Results of a search.
 *
 * @property areaSearchResults Areas that match the query.
 * @property climbSearchResults Climbs that match the query.
 */
data class SearchResults(
  val areaSearchResults: List<AreaSearchResult>,
  val climbSearchResults: List<ClimbSearchResult>,
)

/**
 * A climb that matches a search query.
 *
 * @property id Unique id of the climb.
 * @property name Display name of the climb.
 * @property path Names of the areas from the root area down to the area the climb is in.
 * @property grade Display grade of the climb.
 * @property type Disciplines of the climb formatted for display.
 */
data class ClimbSearchResult(
  val id: String,
  val name: String,
  val path: List<String>,
  val grade: String,
  val type: String,
) {
  /**
   * [path] without the root area, formatted for display.
   */
  val pathText = path.drop(1).joinToString(" / ")

  /**
   * Grade and type of the climb formatted for display.
   */
  val subtitle = listOf(grade, type)
    .filter { it.isNotEmpty() }
    .joinToString(" • ")
}

/**
 * An area that matches a search query.
 *
 * @property id Unique id of the area.
 * @property name Display name of the area.
 * @property pathTokens Names of the areas from the root area down to this area.
 * @property totalClimbs Number of climbs in the area and its sub-areas.
 */
data class AreaSearchResult(
  val id: String,
  val name: String,
  val pathTokens: List<String>,
  val totalClimbs: Int,
) {
  /**
   * [pathTokens] without the root area, formatted for display.
   */
  val pathText = pathTokens.drop(1).joinToString(" / ")
}
