package io.openbeta.data.climb

import io.openbeta.data.remote.fragment.GradesFragment as RemoteGrades

internal fun RemoteGrades.toGradeString(isBoulder: Boolean) = vscale.takeIf { isBoulder } ?: yds
