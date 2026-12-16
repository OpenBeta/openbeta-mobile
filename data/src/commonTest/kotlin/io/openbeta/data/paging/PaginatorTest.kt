package io.openbeta.data.paging

import app.cash.turbine.test
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

private val firstPage = Page<String, String>(
  items = listOf(
    "b",
    "c",
  ),
  nextKey = "second",
)
private val secondPage = Page<String, String>(
  items = listOf("d"),
  nextKey = null,
)

class PaginatorTest {

  private val testDispatcher = StandardTestDispatcher()
  private val source = FakePageSource()
  private val paginator = Paginator(
    scope = CoroutineScope(testDispatcher),
    source = source,
  )

  @Test
  fun `loads the first page on creation`() = runTest(testDispatcher) {
    paginator.pagedList.test {
      assertEquals(PagedList(items = firstPage.items), awaitItem())
    }
  }

  @Test
  fun `loadMore appends the next page`() = runTest(testDispatcher) {
    paginator.pagedList.test {
      skipItems(1)

      paginator.loadMore()

      assertEquals(
        PagedList(
          items = firstPage.items,
          isLoading = true,
        ),
        awaitItem(),
      )
      assertEquals(
        PagedList(
          items = firstPage.items + secondPage.items,
          endReached = true,
        ),
        awaitItem(),
      )
    }
  }

  @Test
  fun `loadMore does nothing once the last page has loaded`() = runTest(testDispatcher) {
    paginator.pagedList.test {
      skipItems(1)
      paginator.loadMore()
      skipItems(2)

      paginator.loadMore()

      expectNoEvents()
    }
  }

  @Test
  fun `loadMore does nothing while a page is loading`() = runTest(testDispatcher) {
    paginator.pagedList.test {
      skipItems(1)

      paginator.loadMore()
      paginator.loadMore()

      skipItems(2)
      expectNoEvents()
    }
  }

  @Test
  fun `failed load keeps the loaded items and loadMore retries it`() = runTest(testDispatcher) {
    paginator.pagedList.test {
      skipItems(1)
      source.pages["second"] = Err(Error.Network)
      paginator.loadMore()
      skipItems(1)

      assertEquals(
        PagedList(
          items = firstPage.items,
          error = Error.Network,
        ),
        awaitItem(),
      )

      source.pages["second"] = Ok(secondPage)
      paginator.loadMore()
      skipItems(1)

      assertEquals(
        PagedList(
          items = firstPage.items + secondPage.items,
          endReached = true,
        ),
        awaitItem(),
      )
    }
  }

  @Test
  fun `created item is added to the front`() = runTest(testDispatcher) {
    paginator.pagedList.test {
      skipItems(1)

      source.createdItems.emit("a")

      assertEquals(
        PagedList(
          items = listOf("a") + firstPage.items,
        ),
        awaitItem(),
      )
    }
  }

  @Test
  fun `created item that was already loaded is not added again`() = runTest(testDispatcher) {
    paginator.pagedList.test {
      skipItems(1)

      source.createdItems.emit("c")

      assertEquals(
        PagedList(
          items = listOf(
            "c",
            "b",
          ),
        ),
        awaitItem(),
      )
    }
  }
}

private class FakePageSource : PageSource<String, String> {

  val pages = mutableMapOf<String?, ErrorOr<Page<String, String>>>(
    null to Ok(firstPage),
    "second" to Ok(secondPage),
  )

  override val createdItems = MutableSharedFlow<String>()

  override suspend fun load(key: String?) = pages.getValue(key)

  override fun itemKey(item: String) = item
}
