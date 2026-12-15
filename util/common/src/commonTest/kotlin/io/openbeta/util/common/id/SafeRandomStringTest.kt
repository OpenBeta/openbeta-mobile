package io.openbeta.util.common.id

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class SafeRandomStringTest {

  @Test
  fun generateDefaultsToTenCharacters() {
    assertEquals(10, SafeRandomString.generate().length)
  }

  @Test
  fun generateReturnsRequestedLength() {
    assertEquals("", SafeRandomString.generate(0))
    assertEquals(64, SafeRandomString.generate(64).length)
  }

  @Test
  fun generateOnlyUsesLettersAndDigits() {
    val value = SafeRandomString.generate(1_000)

    assertTrue(value.all { it in 'A'..'Z' || it in 'a'..'z' || it in '0'..'9' }, value)
  }

  @Test
  fun generateReturnsDifferentValues() {
    assertNotEquals(SafeRandomString.generate(32), SafeRandomString.generate(32))
  }
}
