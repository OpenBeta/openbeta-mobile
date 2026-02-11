package io.openbeta.features.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.collections.immutable.toImmutableMap

@Composable
internal fun VScaleGradeGraph(
  modifier: Modifier = Modifier,
  gradeToCountMap: ImmutableMap<String, Int>,
) {
  val gradeBucketToCountMap = remember(gradeToCountMap) {
    gradeToCountMap.toGradeBucketMap()
      .toImmutableMap()
  }

  // If there are no grades, don't show the graph.
  gradeBucketToCountMap.values.maxOrNull()?.takeIf { it > 0 } ?: return
  GradeGraph(
    modifier = modifier,
    gradeToCountMap = gradeBucketToCountMap,
  )
}

private val gradeBuckets = listOf(
  ">V13" to arrayOf("V13", "V14", "V15", "V16", "V17"),
  "V12" to arrayOf("V12"),
  "V11" to arrayOf("V11"),
  "V10" to arrayOf("V10"),
  "V9" to arrayOf("V9"),
  "V8" to arrayOf("V8"),
  "V7" to arrayOf("V7"),
  "V6" to arrayOf("V6"),
  "V5" to arrayOf("V5"),
  "V4" to arrayOf("V4"),
  "V3" to arrayOf("V3"),
  "V2" to arrayOf("V2"),
  "<V1" to arrayOf("V1", "V0", "VB"),
)

// convert a normal grade to count map to a map of counts for each grade bucket
private fun Map<String, Int>.toGradeBucketMap(): Map<String, Int> {
  val gradeBucketMap = gradeBuckets.reversed()
    .associate { (bucket, _) -> bucket to 0 }
    .toMutableMap()

  forEach { (grade, count) ->
    getBucketForGrade(grade)?.let { group ->
      gradeBucketMap[group] = gradeBucketMap.getValue(group) + count
    }
  }

  return gradeBucketMap
}

/*
 * Find the grade bucket that matches this grade. This is used to group grades on the graph. For example V3+, V3-,
 * V3 would all be in the same V3 grade bucket.
 */
private fun getBucketForGrade(grade: String): String? {
  gradeBuckets.forEach { (bucket, matcher) ->
    if (matcher.any(grade::contains)) {
      return bucket
    }
  }

  return null
}
