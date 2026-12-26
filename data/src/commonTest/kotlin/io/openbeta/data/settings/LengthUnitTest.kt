package io.openbeta.data.settings

import kotlin.test.Test
import kotlin.test.assertEquals

class LengthUnitTest {

  @Test
  fun metersAreUnchanged() {
    assertEquals(30, LengthUnit.Meters.fromMeters(30))
  }

  @Test
  fun shortLengthsAreRoundedToNearestFoot() {
    assertEquals(7, LengthUnit.Feet.fromMeters(2))
    assertEquals(13, LengthUnit.Feet.fromMeters(4))
  }

  @Test
  fun longLengthsAreRoundedToNearestFiveFeet() {
    assertEquals(35, LengthUnit.Feet.fromMeters(10))
    assertEquals(80, LengthUnit.Feet.fromMeters(24))
    assertEquals(100, LengthUnit.Feet.fromMeters(30))
  }
}
