package io.openbeta.data.paging

import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.flow.Flow

/**
 * Source of the items of a [Paginator].
 *
 * @property cachedList Flow of the items in the cache, which emits every time they change.
 * @property loadPage Loads the page with a key, or the first page if the key is null, and adds it to the cache. Returns
 * all items in the cache.
 */
class PageSource<Key : Any, T>(
  val cachedList: Flow<CachedList<Key, T>>,
  val loadPage: suspend (key: Key?) -> ErrorOr<CachedList<Key, T>>,
)
