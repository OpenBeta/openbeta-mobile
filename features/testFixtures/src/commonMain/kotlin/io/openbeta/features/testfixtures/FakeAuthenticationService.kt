package io.openbeta.features.testfixtures

import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import io.openbeta.data.auth.AuthenticationService
import io.openbeta.data.auth.PasskeyChallenge
import io.openbeta.util.common.error.Error
import io.openbeta.util.common.result.ErrorOr
import kotlinx.coroutines.delay
import kotlin.time.Duration

/**
 * [AuthenticationService] that records sign ins and sign outs.
 */
class FakeAuthenticationService : AuthenticationService {

  /**
   * Successful sign ins, oldest first.
   */
  val signIns = mutableListOf<SignIn>()

  /**
   * Successful passkey sign ins, oldest first.
   */
  val passkeySignIns = mutableListOf<PasskeySignIn>()

  /**
   * Challenge returned by every passkey challenge request.
   */
  var passkeyChallenge = PasskeyChallenge(
    session = "session",
    requestJson = "{}",
  )

  /**
   * Number of successful sign outs.
   */
  var signOutCount = 0
    private set

  /**
   * Error returned by every call while set.
   */
  var error: Error? = null

  /**
   * How long signing in takes.
   */
  var signInDelay: Duration = Duration.ZERO

  override suspend fun signIn(
    email: String,
    password: String,
  ): ErrorOr<Unit> {
    delay(signInDelay)
    error?.let { return Err(it) }
    signIns += SignIn(
      email = email,
      password = password,
    )
    return Ok(Unit)
  }

  override suspend fun getPasskeyChallenge(): ErrorOr<PasskeyChallenge> {
    error?.let { return Err(it) }
    return Ok(passkeyChallenge)
  }

  override suspend fun signInWithPasskey(
    session: String,
    responseJson: String,
  ): ErrorOr<Unit> {
    delay(signInDelay)
    error?.let { return Err(it) }
    passkeySignIns += PasskeySignIn(
      session = session,
      responseJson = responseJson,
    )
    return Ok(Unit)
  }

  override suspend fun signOut(): ErrorOr<Unit> {
    error?.let { return Err(it) }
    signOutCount++
    return Ok(Unit)
  }

  /**
   * Arguments of a [signIn] call.
   *
   * @property email Email the user signed in with.
   * @property password Password the user signed in with.
   */
  data class SignIn(
    val email: String,
    val password: String,
  )

  /**
   * Arguments of a [signInWithPasskey] call.
   *
   * @property session Session of the signed challenge.
   * @property responseJson WebAuthn response the user signed in with.
   */
  data class PasskeySignIn(
    val session: String,
    val responseJson: String,
  )
}
