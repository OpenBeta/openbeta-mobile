package io.openbeta.data.bookmark

import app.cash.turbine.test
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.openbeta.data.area.Area
import io.openbeta.data.bookmark.Bookmark.AreaBookmark
import io.openbeta.data.bookmark.Bookmark.ClimbBookmark
import io.openbeta.data.climb.Climb
import io.openbeta.data.climb.Type
import io.openbeta.data.grade.GradeContext
import io.openbeta.data.location.Location
import io.openbeta.data.testfixtures.local.FakeAreaBookmarkLocalDataSource
import io.openbeta.data.testfixtures.local.FakeClimbBookmarkLocalDataSource
import io.openbeta.util.common.error.Error
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class DefaultBookmarkRepositoryTest {

  private val areaBookmarks = FakeAreaBookmarkLocalDataSource()
  private val climbBookmarks = FakeClimbBookmarkLocalDataSource()
  private val testDispatcher = UnconfinedTestDispatcher()
  private val repository = DefaultBookmarkRepository(
    areaBookmarkLocalDataSource = areaBookmarks,
    climbBookmarkLocalDataSource = climbBookmarks,
    coroutineContext = testDispatcher,
  )

  @Test
  fun bookmarksListAreasBeforeClimbs() = runTest(testDispatcher) {
    val areaBookmark = AreaBookmark(
      id = "area",
      name = "Area",
      path = listOf("USA", "Colorado"),
    )
    val climbBookmark = ClimbBookmark(
      id = "climb",
      name = "Climb",
      path = listOf("USA", "Colorado"),
      grade = "5.9",
      types = listOf(Type.TRAD, Type.TR),
    )

    repository.bookmarks.test {
      assertEquals(Ok(emptyList()), awaitItem())

      repository.bookmarkClimb(
        climb(
          id = "climb",
          grade = "5.9",
          types = listOf(Type.TRAD, Type.TR),
        ),
      )
      assertEquals(Ok(listOf(climbBookmark)), awaitItem())

      repository.bookmarkArea(area(id = "area"))
      assertEquals(Ok(listOf(areaBookmark, climbBookmark)), awaitItem())

      repository.removeAreaBookmark("area")
      assertEquals(Ok(listOf(climbBookmark)), awaitItem())

      repository.removeClimbBookmark("climb")
      assertEquals(Ok(emptyList()), awaitItem())
    }
  }

  @Test
  fun isAreaBookmarkedFollowsBookmarks() = runTest(testDispatcher) {
    repository.isAreaBookmarked("area").test {
      assertEquals(Ok(false), awaitItem())

      repository.bookmarkArea(area(id = "area"))
      assertEquals(Ok(true), awaitItem())

      repository.removeAreaBookmark("area")
      assertEquals(Ok(false), awaitItem())
    }
  }

  @Test
  fun isClimbBookmarkedFollowsBookmarks() = runTest(testDispatcher) {
    repository.isClimbBookmarked("climb").test {
      assertEquals(Ok(false), awaitItem())

      repository.bookmarkClimb(climb(id = "climb"))
      assertEquals(Ok(true), awaitItem())

      repository.removeClimbBookmark("climb")
      assertEquals(Ok(false), awaitItem())
    }
  }

  @Test
  fun readErrorFromEitherSourceFailsBookmarks() = runTest(testDispatcher) {
    climbBookmarks.readError = Error.DbError.ReadError

    repository.bookmarks.test {
      assertEquals(Err(Error.DbError.ReadError), awaitItem())
    }
  }

  @Test
  fun writeErrorIsReturned() = runTest(testDispatcher) {
    areaBookmarks.writeError = Error.DbError.WriteError

    assertEquals(Err(Error.DbError.WriteError), repository.bookmarkArea(area(id = "area")))
  }

  @Test
  fun pathTextSkipsRootArea() {
    val bookmark = AreaBookmark(
      id = "area",
      name = "Area",
      path = listOf("USA", "Colorado", "Boulder"),
    )

    assertEquals("Colorado / Boulder", bookmark.pathText)
  }

  private fun area(id: String) = Area(
    id = id,
    metadata = Area.Metadata(
      createdAt = LocalDate(2024, 1, 1),
      updatedAt = LocalDate(2024, 1, 1),
      isLeaf = true,
      leftRightIndex = null,
    ),
    name = "Area",
    description = "",
    areaLocation = "",
    path = listOf("USA", "Colorado"),
    ancestorIds = emptyList(),
    gradeMap = emptyMap(),
    location = Location(
      latitude = 40.0,
      longitude = -105.0,
    ),
    polygon = emptyList(),
    climbCount = Area.ClimbCount(
      total = 0,
      sport = 0,
      trad = 0,
      tr = 0,
      bouldering = 0,
    ),
    children = emptyList(),
    climbs = emptyList(),
    organizations = emptyList(),
    imageByteSum = 0,
    gradeContext = GradeContext.US,
  )

  private fun climb(
    id: String,
    grade: String? = null,
    types: List<Type> = listOf(Type.SPORT),
  ) = Climb(
    id = id,
    metadata = Climb.Metadata(
      leftRightIndex = null,
      createdAt = null,
      updatedAt = null,
    ),
    name = "Climb",
    pathTokens = listOf("USA", "Colorado"),
    location = null,
    ancestorIds = emptyList(),
    description = Climb.Description(
      general = "",
      location = "",
      protection = "",
    ),
    length = null,
    boltCount = null,
    fa = "",
    types = types,
    grade = grade,
    safety = null,
    pitches = emptyList(),
  )
}
