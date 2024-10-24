package io.openbeta.data.auth

import io.openbeta.data.auth.remote.TokenService
import io.openbeta.util.common.result.Result
import io.openbeta.util.common.result.map
import kotlinx.coroutines.withContext
import kotlin.coroutines.CoroutineContext

internal class DefaultAuthenticationService(
  private val tokenService: TokenService,
  private val coroutineContext: CoroutineContext,
) : AuthenticationService {

  override suspend fun signIn(
    email: String,
    password: String,
  ) = withContext(coroutineContext) {
    tokenService.getToken(
      username = email,
      password = password,
    ).map { }
  }

  // TODO: make logout call
  override suspend fun signOut() = Result.success(Unit)
}
