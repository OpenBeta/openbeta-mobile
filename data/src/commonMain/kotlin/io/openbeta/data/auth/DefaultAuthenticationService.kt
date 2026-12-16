package io.openbeta.data.auth

import com.github.michaelbull.result.andThen
import com.github.michaelbull.result.map
import com.github.michaelbull.result.onOk
import io.openbeta.data.auth.local.TokensDataSource
import io.openbeta.data.auth.remote.TokenService
import io.openbeta.data.remote.user.IdTokenParser
import io.openbeta.data.user.UserRepository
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
      idTokenParser.parseUserIdFromIdToken(idToken)
    }.andThen { userId ->
      userRepository.setCurrentUser(userId)
    }
  }

  override suspend fun signOut() = userRepository.deleteUser()
    .onOk {
      tokenService.revokeToken()
      tokensDataSource.clearTokens()
    }
}
