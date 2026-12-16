package io.openbeta.data.paging

import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.flow.Flow

/**
 * Source of the pages loaded by a [Paginator].
 */
interface PageSource<Key : Any, T> {

  /**
   * Flow of items created after their page may already have been loaded.
   */
  val createdItems: Flow<T>

  /**
   * Loads the page with the given [key], or the first page if [key] is null.
   *
   * @return an [ErrorOr] with the page.
   */
  suspend fun load(key: Key?): ErrorOr<Page<Key, T>>

  /**
   * @return a key that is unique to [item] among the items of this source.
   */
  fun itemKey(item: T): Any
}
