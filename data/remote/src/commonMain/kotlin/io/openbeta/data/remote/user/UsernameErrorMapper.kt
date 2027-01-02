package io.openbeta.data.remote.user

import com.apollographql.apollo.exception.ApolloException
import com.apollographql.apollo.exception.ApolloGraphQLException
import io.openbeta.util.common.error.Error.UsernameError

/**
 * @return the reason the server rejected a username, or null if this exception has another cause.
 */
internal fun ApolloException.toUsernameError(): UsernameError? {
  val extensions = (this as? ApolloGraphQLException)?.error?.extensions.orEmpty()

  return when (extensions["code"]) {
    "USERNAME_INVALID" -> UsernameError.InvalidFormat
    "USERNAME_TAKEN" -> UsernameError.Taken
    "USERNAME_CHANGED_TOO_RECENTLY" -> (extensions["daysToWait"] as? Int)?.let(UsernameError::ChangedTooRecently)
    else -> null
  }
}
