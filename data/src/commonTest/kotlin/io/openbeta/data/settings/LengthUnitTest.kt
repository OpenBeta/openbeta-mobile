package io.openbeta.data.settings

import kotlin.test.Test
import kotlin.test.assertEquals

class LengthUnitTest {

  @Test
  fun metersAreUnchanged() {
    assertEquals(30, LengthUnit.Metric.fromMeters(30))
  }

  @Test
  fun shortLengthsAreRoundedToNearestFoot() {
    assertEquals(7, LengthUnit.Imperial.fromMeters(2))
    assertEquals(13, LengthUnit.Imperial.fromMeters(4))
  }

  @Test
  fun longLengthsAreRoundedToNearestFiveFeet() {
    assertEquals(35, LengthUnit.Imperial.fromMeters(10))
    assertEquals(80, LengthUnit.Imperial.fromMeters(24))
    assertEquals(100, LengthUnit.Imperial.fromMeters(30))
  }
}
