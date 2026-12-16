package io.openbeta.data.paging

/**
 * A page of [items] loaded by a [Paginator].
 *
 * @property nextKey Key of the page after this one, or null if this is the last page.
 */
data class Page<Key : Any, T>(
  val items: List<T>,
  val nextKey: Key?,
)
