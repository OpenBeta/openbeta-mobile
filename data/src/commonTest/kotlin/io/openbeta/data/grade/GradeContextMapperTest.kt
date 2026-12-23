package io.openbeta.data.grade

import kotlin.test.Test
import kotlin.test.assertEquals

class GradeContextMapperTest {

  @Test
  fun mapsKnownGradeContext() {
    assertEquals(GradeContext.UIAA, "UIAA".toGradeContext())
  }

  @Test
  fun unknownGradeContextMapsToUnknown() {
    assertEquals(GradeContext.UNKNOWN, "XYZ".toGradeContext())
  }
}
