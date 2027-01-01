package io.openbeta.data.user

import io.openbeta.util.common.error.Error.UsernameError
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class UsernameValidatorTest {

  @Test
  fun validUsernamesHaveNoError() {
    listOf("ab", "Climber99", "madam.honda", "a_b-c.d", "a".repeat(30)).forEach { username ->
      assertNull(validateUsername(username), username)
    }
  }

  @Test
  fun usernamesWithInvalidLengthAreRejected() {
    listOf("", "a", "a".repeat(31)).forEach { username ->
      assertEquals(UsernameError.InvalidFormat, validateUsername(username), username)
    }
  }

  @Test
  fun usernamesWithInvalidCharactersAreRejected() {
    listOf("madam honda", "honda!", "_honda", "honda.", "madam__honda", "madam._honda", "hondá").forEach { username ->
      assertEquals(UsernameError.InvalidFormat, validateUsername(username), username)
    }
  }

  @Test
  fun usernamesWithReservedWordsAreRejected() {
    listOf("OpenBeta", "0penbeta", "the-admin", "undefined1", "nullable").forEach { username ->
      assertEquals(UsernameError.Reserved, validateUsername(username), username)
    }
  }
}
