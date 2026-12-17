package io.openbeta.data.local.download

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

class DownloadedAreaRoomDataSourceTest {

  private val dao = FakeDownloadedAreaDao()
  private val dataSource = DownloadedAreaRoomDataSource(dao)
  private val downloadedArea = DownloadedArea(
    id = "area",
    name = "Area",
    path = listOf("USA", "Colorado"),
    ancestorIds = listOf("usa", "colorado"),
  )

  @BeforeTest
  fun setUp() {
    Logger.setLogWriters(CommonWriter())
  }

  @Test
  fun downloadedAreasFollowPutsAndDeletes() = runTest {
    dataSource.downloadedAreas.test {
      assertEquals(Ok(emptyList()), awaitItem())

      assertEquals(Ok(Unit), dataSource.putDownloadedArea(downloadedArea))
      assertEquals(Ok(listOf(downloadedArea)), awaitItem())

      assertEquals(Ok(Unit), dataSource.deleteDownloadedArea("area"))
      assertEquals(Ok(emptyList()), awaitItem())
    }
  }

  @Test
  fun isAnyAreaDownloadedFollowsPutsAndDeletes() = runTest {
    dataSource.isAnyAreaDownloaded(listOf("usa", "area")).test {
      assertEquals(Ok(false), awaitItem())

      dataSource.putDownloadedArea(downloadedArea)
      assertEquals(Ok(true), awaitItem())

      dataSource.deleteDownloadedArea("area")
      assertEquals(Ok(false), awaitItem())
    }
  }

  @Test
  fun readFailuresEmitReadErrorAndComplete() = runTest {
    dao.error = SQLiteException("closed")

    dataSource.downloadedAreas.test {
      assertEquals(Err(Error.DbError.ReadError), awaitItem())
      awaitComplete()
    }
    dataSource.isAnyAreaDownloaded(listOf("area")).test {
      assertEquals(Err(Error.DbError.ReadError), awaitItem())
      awaitComplete()
    }
  }

  @Test
  fun writeFailuresReturnWriteError() = runTest {
    dao.error = SQLiteException("full")

    assertEquals(Err(Error.DbError.WriteError), dataSource.putDownloadedArea(downloadedArea))
    assertEquals(Err(Error.DbError.WriteError), dataSource.deleteDownloadedArea("area"))
  }
}
