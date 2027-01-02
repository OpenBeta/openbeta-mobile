package io.openbeta.data.auth

import com.github.michaelbull.result.andThen
import com.github.michaelbull.result.map
import com.github.michaelbull.result.onOk
import io.openbeta.data.auth.local.TokensDataSource
import io.openbeta.data.auth.remote.Token
import io.openbeta.data.auth.remote.TokenService
import io.openbeta.data.remote.user.IdTokenParser
import io.openbeta.data.user.UserRepository
import io.openbeta.util.common.result.ErrorOr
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
    ).setCurrentUser()
  }

  override suspend fun getPasskeyChallenge() = withContext(coroutineContext) {
    tokenService.getPasskeyChallenge()
      .map { challenge ->
        PasskeyChallenge(
          session = challenge.session,
          requestJson = challenge.requestJson,
        )
      }
  }

  override suspend fun signInWithPasskey(
    session: String,
    responseJson: String,
  ) = withContext(coroutineContext) {
    tokenService.getTokenWithPasskey(
      session = session,
      responseJson = responseJson,
    ).setCurrentUser()
  }

  override suspend fun signOut() = withContext(coroutineContext) {
    userRepository.deleteUser()
      .onOk {
        tokenService.revokeToken()
        tokensDataSource.clearTokens()
      }
  }

  private suspend fun ErrorOr<Token>.setCurrentUser() = map { token ->
    idTokenParser.parseUserIdFromIdToken(token.idToken)
  }.andThen { userId ->
    userRepository.setCurrentUser(userId)
  }
}
