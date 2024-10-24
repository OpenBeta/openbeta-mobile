package io.openbeta.data.auth

import io.openbeta.data.auth.local.TokensDataSource
import io.openbeta.data.auth.remote.TokenService
import io.openbeta.data.remote.user.IdTokenParser
import io.openbeta.data.user.UserRepository
import io.openbeta.data.user.toDomainModel
import io.openbeta.util.common.result.flatMap
import io.openbeta.util.common.result.map
import io.openbeta.util.common.result.onSuccess
import kotlinx.coroutines.withContext
import kotlin.coroutines.CoroutineContext

internal class DefaultAuthenticationService(
  private val tokenService: TokenService,
  private val idTokenParser: IdTokenParser,
  private val tokensDataSource: TokensDataSource,
  private val userRepository: UserRepository,
  private val coroutineContext: CoroutineContext,
) : AuthenticationService {

  override suspend fun signIn(
    email: String,
    password: String,
  ) = withContext(coroutineContext) {
    tokenService.getToken(
      username = email,
      password = password,
    ).map { token ->
      val idToken = token.idToken
      idTokenParser.parseIdToken(idToken).toDomainModel()
    }.flatMap { user ->
      userRepository.setUser(user)
    }
  }

  // TODO: make logout call
  override suspend fun signOut() = userRepository.deleteUser()
    .onSuccess { tokensDataSource.clearTokens() }
}
