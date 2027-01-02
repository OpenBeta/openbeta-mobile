package io.openbeta.data.user

import io.openbeta.util.common.error.Error.UsernameError

private const val MIN_LENGTH = 2
private const val MAX_LENGTH = 30
private val formatRegex = Regex("[a-zA-Z0-9]+([_.-][a-zA-Z0-9]+)*")
private val reservedWordsRegex = Regex(
  pattern = "openbeta|0penbeta|admin|undefined|null",
  option = RegexOption.IGNORE_CASE,
)

/**
 * Checks [username] against the rules of the server. Only the server knows if it is taken or was changed too recently.
 *
 * @return the rule that [username] breaks, or null if it is valid.
 */
fun validateUsername(username: String): UsernameError? = when {
  username.length !in MIN_LENGTH..MAX_LENGTH || !formatRegex.matches(username) -> UsernameError.InvalidFormat
  reservedWordsRegex.containsMatchIn(username) -> UsernameError.Reserved
  else -> null
}
