package io.openbeta.data.paging

/**
 * The [items] of every page that is in the cache.
 *
 * @property nextKey Key of the page after the last item, or null if all pages are in the cache.
 */
data class CachedList<Key : Any, T>(
  val items: List<T>,
  val nextKey: Key?,
)
