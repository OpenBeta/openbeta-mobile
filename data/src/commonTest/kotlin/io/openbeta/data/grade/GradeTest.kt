package io.openbeta.data.grade

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

private val vScaleDisplayNames = VScaleGrade.entries.map { it.displayName }

private val splitVScaleGrade = Regex("V(\\d+)-(\\d+)")

class GradeTest {

  @Test
  fun vScaleDisplayNamesAreUnique() {
    assertEquals(vScaleDisplayNames, vScaleDisplayNames.distinct())
  }

  @Test
  fun ydsDisplayNamesAreUnique() {
    val displayNames = YdsGrade.entries.map { it.displayName }

    assertEquals(displayNames, displayNames.distinct())
  }

  @Test
  fun vScaleSplitGradesCoverEachStepUpToVSeven() {
    assertEquals(
      listOf(
        "V0-1",
        "V1-2",
        "V2-3",
        "V3-4",
        "V4-5",
        "V5-6",
        "V6-7",
      ),
      vScaleDisplayNames.filter { splitVScaleGrade.matches(it) },
    )
  }

  @Test
  fun vScaleSplitGradesSitBetweenTheirGrades() {
    vScaleDisplayNames.forEachIndexed { index, displayName ->
      val (lower, upper) = splitVScaleGrade.matchEntire(displayName)?.destructured ?: return@forEachIndexed

      assertTrue(vScaleDisplayNames.indexOf("V$lower") < index, displayName)
      assertTrue(vScaleDisplayNames.indexOf("V$upper") > index, displayName)
    }
  }
}
