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

private val canyon = DownloadedArea(
  id = "canyon",
  name = "Canyon",
  path = listOf("USA", "Canyon"),
  ancestorIds = listOf("usa", "canyon"),
  totalClimbs = 1,
  imageByteSum = 0,
  includesImages = false,
)

private val wall = DownloadedArea(
  id = "wall",
  name = "Wall",
  path = listOf("USA", "Canyon", "Wall"),
  ancestorIds = listOf("usa", "canyon", "wall"),
  totalClimbs = 1,
  imageByteSum = 0,
  includesImages = false,
)

private val climb = DownloadedClimb(
  id = "climb",
  name = "Climb",
  path = listOf("USA", "Canyon", "Wall"),
  grade = "5.10a",
  types = listOf("SPORT"),
  ancestorIds = listOf("usa", "canyon", "wall"),
)

class DownloadedAreaRoomDataSourceTest {

  private val dao = FakeDownloadedAreaDao()
  private val dataSource = DownloadedAreaRoomDataSource(
    downloadedAreaDao = dao,
    downloadSearchDao = FakeDownloadSearchDao(dao),
  )

  @BeforeTest
  fun setUp() {
    Logger.setLogWriters(CommonWriter())
  }

  @Test
  fun downloadedAreasFollowPutsAndDeletes() = runTest {
    dataSource.downloadedAreas.test {
      assertEquals(Ok(emptyList()), awaitItem())

      assertEquals(
        Ok(Unit),
        dataSource.putDownload(
          downloadedAreas = listOf(wall),
          downloadedClimbs = listOf(climb),
        ),
      )
      assertEquals(Ok(listOf(wall)), awaitItem())

      assertEquals(Ok(Unit), dataSource.deleteDownloadedArea("wall"))
      assertEquals(Ok(emptyList()), awaitItem())
    }
  }

  @Test
  fun deletingDownloadDeletesItsSubAreasAndClimbs() = runTest {
    dataSource.putDownload(
      downloadedAreas = listOf(
        canyon,
        wall,
      ),
      downloadedClimbs = listOf(climb),
    )

    dataSource.deleteDownloadedArea("canyon")

    dao.downloadedAreas.test {
      assertEquals(emptyList(), awaitItem())
    }
    dao.downloadedClimbs.test {
      assertEquals(emptyList(), awaitItem())
    }
  }

  @Test
  fun puttingDownloadAgainRemovesMissingSubAreasAndClimbs() = runTest {
    dataSource.putDownload(
      downloadedAreas = listOf(
        canyon,
        wall,
      ),
      downloadedClimbs = listOf(climb),
    )

    dataSource.putDownload(
      downloadedAreas = listOf(canyon),
      downloadedClimbs = emptyList(),
    )

    assertEquals(listOf(canyon), dao.downloadedAreas.value)
    assertEquals(emptyList(), dao.downloadedClimbs.value)
  }

  @Test
  fun downloadedAreasExcludeAreasInsideOtherDownloads() = runTest {
    dataSource.downloadedAreas.test {
      assertEquals(Ok(emptyList()), awaitItem())

      dataSource.putDownload(
        downloadedAreas = listOf(wall),
        downloadedClimbs = listOf(climb),
      )
      assertEquals(Ok(listOf(wall)), awaitItem())

      dataSource.putDownload(
        downloadedAreas = listOf(
          canyon,
          wall,
        ),
        downloadedClimbs = listOf(climb),
      )
      // The fake has no transactions, so it also emits the state between the delete and the insert
      assertEquals(Ok(listOf(canyon)), expectMostRecentItem())
    }
  }

  @Test
  fun isAnyAreaDownloadedFollowsPutsAndDeletes() = runTest {
    dataSource.isAnyAreaDownloaded(listOf("usa", "wall")).test {
      assertEquals(Ok(false), awaitItem())

      dataSource.putDownload(
        downloadedAreas = listOf(wall),
        downloadedClimbs = listOf(climb),
      )
      assertEquals(Ok(true), awaitItem())

      dataSource.deleteDownloadedArea("wall")
      assertEquals(Ok(false), awaitItem())
    }
  }

  @Test
  fun downloadedIdsIncludeAreasAndClimbs() = runTest {
    dataSource.putDownload(
      downloadedAreas = listOf(wall),
      downloadedClimbs = listOf(climb),
    )

    assertEquals(
      Ok(
        setOf(
          "wall",
          "climb",
        ),
      ),
      dataSource.getDownloadedIds(
        listOf(
          "wall",
          "climb",
          "canyon",
        ),
      ),
    )
  }

  @Test
  fun searchMatchesSubAreasAndClimbsByName() = runTest {
    dataSource.putDownload(
      downloadedAreas = listOf(
        canyon,
        wall,
      ),
      downloadedClimbs = listOf(climb),
    )

    assertEquals(Ok(listOf(wall)), dataSource.searchDownloadedAreas("wal"))
    assertEquals(Ok(listOf(climb)), dataSource.searchDownloadedClimbs("CLIMB"))
  }

  @Test
  fun readFailuresEmitReadErrorAndComplete() = runTest {
    dao.error = SQLiteException("closed")

    dataSource.downloadedAreas.test {
      assertEquals(Err(Error.DbError.ReadError), awaitItem())
      awaitComplete()
    }
    dataSource.isAnyAreaDownloaded(listOf("wall")).test {
      assertEquals(Err(Error.DbError.ReadError), awaitItem())
      awaitComplete()
    }
    assertEquals(Err(Error.DbError.ReadError), dataSource.getDownloadedIds(listOf("wall")))
    assertEquals(Err(Error.DbError.ReadError), dataSource.searchDownloadedAreas("wall"))
    assertEquals(Err(Error.DbError.ReadError), dataSource.searchDownloadedClimbs("climb"))
  }

  @Test
  fun writeFailuresReturnWriteError() = runTest {
    dao.error = SQLiteException("full")

    assertEquals(
      Err(Error.DbError.WriteError),
      dataSource.putDownload(
        downloadedAreas = listOf(wall),
        downloadedClimbs = listOf(climb),
      ),
    )
    assertEquals(Err(Error.DbError.WriteError), dataSource.deleteDownloadedArea("wall"))
  }
}
