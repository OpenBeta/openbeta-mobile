package io.openbeta.data.local.bookmark

import androidx.sqlite.SQLiteException
import app.cash.turbine.test
import co.touchlab.kermit.CommonWriter
import co.touchlab.kermit.Logger
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.openbeta.util.common.error.Error
import kotlinx.coroutines.test.runTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

class AreaBookmarkRoomDataSourceTest {

  private val dao = FakeAreaBookmarkDao()
  private val dataSource = AreaBookmarkRoomDataSource(dao)
  private val bookmark = AreaBookmark(
    id = "area",
    name = "Area",
    path = listOf("USA", "Colorado"),
  )

  @BeforeTest
  fun setUp() {
    Logger.setLogWriters(CommonWriter())
  }

  @Test
  fun bookmarksFollowPutsAndDeletes() = runTest {
    dataSource.bookmarks.test {
      assertEquals(Ok(emptyList()), awaitItem())

      assertEquals(Ok(Unit), dataSource.putAreaBookmark(bookmark))
      assertEquals(Ok(listOf(bookmark)), awaitItem())

      assertEquals(Ok(Unit), dataSource.deleteAreaBookmark("area"))
      assertEquals(Ok(emptyList()), awaitItem())
    }
  }

  @Test
  fun isAreaBookmarkedFollowsPutsAndDeletes() = runTest {
    dataSource.isAreaBookmarked("area").test {
      assertEquals(Ok(false), awaitItem())

      dataSource.putAreaBookmark(bookmark)
      assertEquals(Ok(true), awaitItem())

      dataSource.deleteAreaBookmark("area")
      assertEquals(Ok(false), awaitItem())
    }
  }

  @Test
  fun readFailuresEmitReadErrorAndComplete() = runTest {
    dao.error = SQLiteException("closed")

    dataSource.bookmarks.test {
      assertEquals(Err(Error.DbError.ReadError), awaitItem())
      awaitComplete()
    }
    dataSource.isAreaBookmarked("area").test {
      assertEquals(Err(Error.DbError.ReadError), awaitItem())
      awaitComplete()
    }
  }

  @Test
  fun writeFailuresReturnWriteError() = runTest {
    dao.error = SQLiteException("full")

    assertEquals(Err(Error.DbError.WriteError), dataSource.putAreaBookmark(bookmark))
    assertEquals(Err(Error.DbError.WriteError), dataSource.deleteAreaBookmark("area"))
  }
}
