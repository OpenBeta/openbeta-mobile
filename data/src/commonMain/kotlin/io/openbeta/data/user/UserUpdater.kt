package io.openbeta.data.user

import io.openbeta.data.local.user.User
import io.openbeta.data.local.user.UserLocalDataSource
import io.openbeta.util.common.result.onSuccess
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlin.coroutines.CoroutineContext

/**
 * This class updates the currently signed in [User] when the app starts.
 */
internal class UserUpdater(
  private val userRepository: UserRepository,
  private val userLocalDataSource: UserLocalDataSource,
  coroutineContext: CoroutineContext,
) {

  private val coroutineScope = CoroutineScope(coroutineContext)

  init {
    fetchUser()
  }

  private fun fetchUser() = coroutineScope.launch {
    userLocalDataSource.user.first()
      // We don't really care about a failure. If it fails, we just update the user on the next app launch.
      .onSuccess { onFetchUserSuccess(it) }
  }

  private suspend fun onFetchUserSuccess(user: User?) {
    user ?: return

    userRepository.setCurrentUser(user.id)
  }
}
