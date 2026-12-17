package io.openbeta.data.local.download

/**
 * @return the areas that are not inside another area in the list.
 */
fun List<DownloadedArea>.withoutSubAreas(): List<DownloadedArea> {
  val ids = map { it.id }.toSet()
  return filter { area -> (area.ancestorIds - area.id).none { it in ids } }
}
