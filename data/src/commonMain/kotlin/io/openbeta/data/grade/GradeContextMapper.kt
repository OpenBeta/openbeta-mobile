package io.openbeta.data.grade

/**
 * @return the [GradeContext] with this code, or [GradeContext.UNKNOWN] if the code isn't recognized.
 */
internal fun String.toGradeContext() = GradeContext.entries.firstOrNull { it.name == this } ?: GradeContext.UNKNOWN
