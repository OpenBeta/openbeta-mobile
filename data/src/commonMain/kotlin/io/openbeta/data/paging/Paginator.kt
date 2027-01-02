package io.openbeta.data.paging

import com.github.michaelbull.result.onErr
import com.github.michaelbull.result.onOk
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Shows the cached items of a [PageSource] and loads more pages into the cache. The first page is loaded on creation.
 *
 * Not thread safe, so [scope] and every caller have to use the same thread.
 */
class Paginator<Key : Any, T>(
  private val scope: CoroutineScope,
  private val source: PageSource<Key, T>,
) {

  private val _pagedList = MutableStateFlow(PagedList<T>(isLoading = true))
  private var nextKey: Key? = null
  private var refreshJob: Job? = null
  private var loadMoreJob: Job? = null

  /**
   * [StateFlow] of the items loaded so far.
   */
  val pagedList: StateFlow<PagedList<T>> = _pagedList.asStateFlow()

  init {
    source.cachedList
      .onEach { cachedList -> show(cachedList) }
      .launchIn(scope)
    refresh()
  }

  /**
   * Loads the first page again. Does nothing while it is already loading.
   */
  fun refresh() {
    if (refreshJob?.isActive == true) return
    refreshJob = load(key = null)
  }

  /**
   * Loads the next page, or retries it if it failed. Does nothing while it is already loading or if there are no more
   * pages.
   */
  fun loadMore() {
    val key = nextKey ?: return
    if (loadMoreJob?.isActive == true) return
    loadMoreJob = load(key)
  }

  private fun load(key: Key?) = scope.launch {
    _pagedList.update { pagedList ->
      pagedList.copy(
        isLoading = true,
        error = null,
      )
    }
    source.loadPage(key)
      .onOk { cachedList ->
        show(cachedList)
        _pagedList.update { pagedList -> pagedList.copy(isLoading = false) }
      }
      .onErr { error ->
        _pagedList.update { pagedList ->
          pagedList.copy(
            isLoading = false,
            error = error,
          )
        }
      }
  }

  private fun show(cachedList: CachedList<Key, T>) {
    nextKey = cachedList.nextKey
    _pagedList.update { pagedList -> pagedList.copy(items = cachedList.items) }
  }
}
