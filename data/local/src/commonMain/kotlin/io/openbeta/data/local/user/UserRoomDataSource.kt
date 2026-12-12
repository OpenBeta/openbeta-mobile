package io.openbeta.data.local.user

import androidx.sqlite.SQLiteException
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.log.log
import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

internal class UserRoomDataSource(
  private val userDao: UserDao,
) : UserLocalDataSource {

  override val user = userDao.getUser()
    .map { Ok(it) as ErrorOr<User?> }
    .catch { e ->
      log.e(e) { "Error reading user" }

      emit(Err(Error.DbError.ReadError))
    }

  override suspend fun setUser(user: User) = try {
    userDao.putUser(user)
    Ok(Unit)
  } catch (e: SQLiteException) {
    log.e(e) { "Error writing user" }

    Err(Error.DbError.WriteError)
  }

  override suspend fun deleteUser() = try {
    userDao.deleteUser()
    Ok(Unit)
  } catch (e: SQLiteException) {
    log.e(e) { "Error deleting user" }

    Err(Error.DbError.WriteError)
  }
}
