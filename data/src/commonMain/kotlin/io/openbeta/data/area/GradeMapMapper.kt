package io.openbeta.data.area

import kotlinx.collections.immutable.persistentMapOf
import kotlinx.collections.immutable.toImmutableMap
import io.openbeta.data.remote.fragment.AreaFragment as RemoteArea

internal fun RemoteArea.getGradeMap() = aggregate?.byGrade?.filterNotNull()
  ?.associate { it.label.orEmpty() to (it.count ?: 0) }
  ?.toImmutableMap()
  ?: persistentMapOf()
