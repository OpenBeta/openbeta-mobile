package io.openbeta.data.climb

import io.openbeta.data.local.climb.Grades as LocalGrades
import io.openbeta.data.remote.fragment.GradesFragment as RemoteGrades

internal fun RemoteGrades.toDomainModel(isBoulder: Boolean) = vscale.takeIf { isBoulder } ?: yds

internal fun LocalGrades.toDomainModel(isBoulder: Boolean) = vScale.takeIf { isBoulder } ?: yds
