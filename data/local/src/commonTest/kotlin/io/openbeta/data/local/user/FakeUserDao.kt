package io.openbeta.data.local.user

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

internal class FakeUserDao : UserDao {

  private val user = MutableStateFlow<User?>(null)

  var error: Throwable? = null

  override fun getUser() = user.map { user ->
    error?.let { throw it }
    user
  }

  override suspend fun putUser(user: User) {
    error?.let { throw it }
    this.user.value = user
  }

  override suspend fun deleteUser() {
    error?.let { throw it }
    user.value = null
  }
}
