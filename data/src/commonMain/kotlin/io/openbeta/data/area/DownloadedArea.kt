package io.openbeta.data.area

import kotlinx.datetime.LocalDate

/**
 * An area downloaded for offline use.
 *
 * @property id Id of the downloaded area.
 * @property name Display name of the area.
 * @property path Names of the areas from the root area down to the downloaded area.
 * @property ancestorIds Ids of the areas from the root area down to the downloaded area.
 * @property imageByteSum Total size in bytes of all images in the area and its sub-areas.
 * @property includesImages Whether the images of the area were downloaded with it.
 * @property lastUpdated Date the area was last downloaded.
 */
data class DownloadedArea(
  val id: String,
  val name: String,
  val path: List<String>,
  val ancestorIds: List<String>,
  val imageByteSum: Long,
  val includesImages: Boolean,
  val lastUpdated: LocalDate,
) {

  /**
   * [path] without the root area, formatted for display.
   */
  val pathText = path.drop(1).joinToString(" / ")
}
