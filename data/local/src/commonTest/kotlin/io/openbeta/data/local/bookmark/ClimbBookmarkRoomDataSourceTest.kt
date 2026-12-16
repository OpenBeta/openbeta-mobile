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

class ClimbBookmarkRoomDataSourceTest {

  private val dao = FakeClimbBookmarkDao()
  private val dataSource = ClimbBookmarkRoomDataSource(dao)
  private val bookmark = ClimbBookmark(
    id = "climb",
    name = "Climb",
    path = listOf("USA", "Colorado"),
    grade = "5.10a",
    types = listOf("SPORT"),
  )

  @BeforeTest
  fun setUp() {
    Logger.setLogWriters(CommonWriter())
  }

  @Test
  fun bookmarksFollowPutsAndDeletes() = runTest {
    dataSource.bookmarks.test {
      assertEquals(Ok(emptyList()), awaitItem())

      assertEquals(Ok(Unit), dataSource.putClimbBookmark(bookmark))
      assertEquals(Ok(listOf(bookmark)), awaitItem())

      assertEquals(Ok(Unit), dataSource.deleteClimbBookmark("climb"))
      assertEquals(Ok(emptyList()), awaitItem())
    }
  }

  @Test
  fun isClimbBookmarkedFollowsPutsAndDeletes() = runTest {
    dataSource.isClimbBookmarked("climb").test {
      assertEquals(Ok(false), awaitItem())

      dataSource.putClimbBookmark(bookmark)
      assertEquals(Ok(true), awaitItem())

      dataSource.deleteClimbBookmark("climb")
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
    dataSource.isClimbBookmarked("climb").test {
      assertEquals(Err(Error.DbError.ReadError), awaitItem())
      awaitComplete()
    }
  }

  @Test
  fun writeFailuresReturnWriteError() = runTest {
    dao.error = SQLiteException("full")

    assertEquals(Err(Error.DbError.WriteError), dataSource.putClimbBookmark(bookmark))
    assertEquals(Err(Error.DbError.WriteError), dataSource.deleteClimbBookmark("climb"))
  }
}
