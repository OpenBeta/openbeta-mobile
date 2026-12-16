package io.openbeta.data.local.user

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

class UserRoomDataSourceTest {

  private val dao = FakeUserDao()
  private val dataSource = UserRoomDataSource(dao)
  private val user = User(
    id = "id",
    name = "Climber",
    username = "climber",
    bio = "Bio",
    profileImage = null,
  )

  @BeforeTest
  fun setUp() {
    Logger.setLogWriters(CommonWriter())
  }

  @Test
  fun userFollowsSetsAndDeletes() = runTest {
    dataSource.user.test {
      assertEquals(Ok(null), awaitItem())

      assertEquals(Ok(Unit), dataSource.setUser(user))
      assertEquals(Ok(user), awaitItem())

      assertEquals(Ok(Unit), dataSource.deleteUser())
      assertEquals(Ok(null), awaitItem())
    }
  }

  @Test
  fun readFailureEmitsReadErrorAndCompletes() = runTest {
    dao.error = SQLiteException("closed")

    dataSource.user.test {
      assertEquals(Err(Error.DbError.ReadError), awaitItem())
      awaitComplete()
    }
  }

  @Test
  fun writeFailuresReturnWriteError() = runTest {
    dao.error = SQLiteException("full")

    assertEquals(Err(Error.DbError.WriteError), dataSource.setUser(user))
    assertEquals(Err(Error.DbError.WriteError), dataSource.deleteUser())
  }
}
