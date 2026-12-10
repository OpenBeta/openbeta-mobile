package io.openbeta.data.area

import io.openbeta.data.remote.fragment.AreaFragment as RemoteArea

internal fun RemoteArea.getGradeMap() = aggregate?.byGrade?.filterNotNull()
  ?.associate { it.label.orEmpty() to (it.count ?: 0) }
  ?.toMap()
  .orEmpty()
