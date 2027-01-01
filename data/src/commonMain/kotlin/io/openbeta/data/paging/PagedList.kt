package io.openbeta.data.paging

import io.openbeta.util.common.error.Error

/**
 * The items of a [Paginator], and the status of its latest load.
 *
 * @property items Items of every page loaded so far, in order.
 * @property isLoading Whether a page is loading.
 * @property error Error of the latest load, or null if it succeeded or is still running.
 */
data class PagedList<T>(
  val items: List<T> = emptyList(),
  val isLoading: Boolean = false,
  val error: Error? = null,
)
