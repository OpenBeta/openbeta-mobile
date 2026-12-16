package io.openbeta.data.local.db

import kotlin.test.Test
import kotlin.test.assertEquals

class CommonTypeConvertersTest {

  private val converters = CommonTypeConverters()

  @Test
  fun listRoundTrips() {
    val list = listOf("USA", "Colorado", "Boulder Canyon")

    assertEquals("USA,Colorado,Boulder Canyon", converters.listToString(list))
    assertEquals(list, converters.stringToList(converters.listToString(list)))
  }

  @Test
  fun mapRoundTrips() {
    val map = mapOf("5.10a" to 3, "V4" to 12)

    assertEquals("5.10a=3,V4=12", converters.stringIntMapToString(map))
    assertEquals(map, converters.stringToIntStringMap(converters.stringIntMapToString(map)))
  }

  @Test
  fun emptyListRoundTrips() {
    assertEquals(emptyList(), converters.stringToList(converters.listToString(emptyList())))
  }

  @Test
  fun emptyMapRoundTrips() {
    assertEquals(emptyMap(), converters.stringToIntStringMap(converters.stringIntMapToString(emptyMap())))
  }
}
