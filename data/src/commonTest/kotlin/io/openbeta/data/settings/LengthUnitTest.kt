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

  @Test
  fun lengthsAreConvertedToNearestMeter() {
    assertEquals(30, LengthUnit.Metric.toMeters(30))
    assertEquals(24, LengthUnit.Imperial.toMeters(80))
    assertEquals(25, LengthUnit.Imperial.toMeters(81))
    assertEquals(30, LengthUnit.Imperial.toMeters(100))
  }
}
