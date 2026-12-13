package io.openbeta.features.common

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.openbeta.ui.common.theme.OpenBetaTheme

@Composable
internal fun YdsGradeGraph(
  gradeToCountMap: Map<String, Int>,
  modifier: Modifier = Modifier,
) {
  val gradeBucketToCountMap = remember(gradeToCountMap) {
    gradeToCountMap.toGradeBucketMap()
      .toMap()
  }

  // If there are no grades, don't show the graph.
  gradeBucketToCountMap.values.maxOrNull()?.let { if (it <= 0) return }
  GradeGraph(
    modifier = modifier,
    gradeToCountMap = gradeBucketToCountMap,
  )
}

private val gradeBuckets = listOf(
  ">5.14" to arrayOf("5.14", "5.15"),
  "5.13" to arrayOf("5.13"),
  "5.12" to arrayOf("5.12"),
  "5.11" to arrayOf("5.11"),
  "5.10" to arrayOf("5.10"),
  "5.9" to arrayOf("5.9"),
  "5.8" to arrayOf("5.8"),
  "5.7" to arrayOf("5.7"),
  "<5.6" to arrayOf("5.0", "5.1", "5.2", "5.3", "5.4", "5.5", "5.6"),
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
 * Find the grade bucket that matches this grade. This is used to group grades on the graph. For example 5.11+, 5.11a,
 * 5.11c would all be in the same 5.11 grade bucket.
 */
private fun getBucketForGrade(grade: String): String? {
  gradeBuckets.forEach { (bucket, matcher) ->
    if (matcher.any(grade::contains)) {
      return bucket
    }
  }

  return null
}

@Preview
@Composable
private fun YdsGradeGraphPreview() = OpenBetaTheme {
  Surface {
    YdsGradeGraph(
      modifier = Modifier.fillMaxWidth()
        .height(250.dp),
      gradeToCountMap = mapOf(
        "5.4" to 1,
        "5.5" to 3,
        "5.6" to 8,
        "5.7" to 21,
        "5.8" to 35,
        "5.9" to 7,
        "5.10" to 92,
        "5.11" to 23,
        "5.12" to 6,
        "5.13" to 1,
      ),
    )
  }
}
