package io.openbeta.data.remote.user

import io.openbeta.data.remote.UserQuery
import io.openbeta.util.common.result.Result

/**
 * Data source for fetching user data from the server.
 */
interface UserRemoteDataSource {

  /**
   * Fetches the user object with the given [id] from the server.
   */
  suspend fun getUser(id: String): Result<UserQuery.GetUserPublicProfileByUuid>
}
