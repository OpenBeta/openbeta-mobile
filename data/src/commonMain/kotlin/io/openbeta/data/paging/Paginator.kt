package io.openbeta.data.paging

import com.github.michaelbull.result.fold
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
 * Loads the pages of a [PageSource] one after another and keeps every item loaded so far. The first page is loaded on
 * creation, and items created by the source are added to the front.
 */
class Paginator<Key : Any, T>(
  private val scope: CoroutineScope,
  private val source: PageSource<Key, T>,
) {

  private val _pagedList = MutableStateFlow(PagedList<T>())
  private var nextKey: Key? = null
  private var loadJob: Job? = null

  /**
   * [StateFlow] of the items loaded so far.
   */
  val pagedList: StateFlow<PagedList<T>> = _pagedList.asStateFlow()

  init {
    loadNextPage()
    source.createdItems
      .onEach { item ->
        _pagedList.update { pagedList ->
          pagedList.copy(items = (listOf(item) + pagedList.items).distinctBy(source::itemKey))
        }
      }
      .launchIn(scope)
  }

  /**
   * Loads the next page, or retries the latest load if it failed. Does nothing while a page is loading or once the
   * last page has been loaded.
   */
  fun loadMore() {
    if (loadJob?.isActive == true || _pagedList.value.endReached) return
    loadNextPage()
  }

  private fun loadNextPage() {
    _pagedList.update { pagedList ->
      pagedList.copy(
        isLoading = true,
        error = null,
      )
    }
    loadJob = scope.launch {
      source.load(nextKey).fold(
        success = { page ->
          nextKey = page.nextKey
          _pagedList.update { pagedList ->
            PagedList(
              items = (pagedList.items + page.items).distinctBy(source::itemKey),
              endReached = page.nextKey == null,
            )
          }
        },
        failure = { error ->
          _pagedList.update { pagedList ->
            pagedList.copy(
              isLoading = false,
              error = error,
            )
          }
        },
      )
    }
  }
}
