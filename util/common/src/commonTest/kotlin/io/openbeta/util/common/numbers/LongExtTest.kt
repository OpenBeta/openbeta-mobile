package io.openbeta.util.common.numbers

import kotlin.test.Test
import kotlin.test.assertEquals

class LongExtTest {

  @Test
  fun toMbConvertsWholeMebibytes() {
    assertEquals(0, 0L.toMb())
    assertEquals(1, 1_048_576L.toMb())
    assertEquals(25, 26_214_400L.toMb())
  }

  @Test
  fun toMbRoundsDown() {
    assertEquals(0, 1_048_575L.toMb())
    assertEquals(1, 1_572_864L.toMb())
  }
}
