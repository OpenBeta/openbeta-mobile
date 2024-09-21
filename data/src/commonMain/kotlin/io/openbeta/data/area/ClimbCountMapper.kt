package io.openbeta.data.area

import io.openbeta.data.local.area.Area as LocalArea
import io.openbeta.data.remote.AreaQuery.Area as RemoteArea

internal fun RemoteArea.getClimbCountDomainModel() = Area.ClimbCount(
  total = totalClimbs,
  sport = aggregate?.byDiscipline?.sport?.total ?: 0,
  trad = aggregate?.byDiscipline?.trad?.total ?: 0,
  tr = aggregate?.byDiscipline?.tr?.total ?: 0,
  bouldering = aggregate?.byDiscipline?.bouldering?.total ?: 0,
)

internal fun LocalArea.ClimbCount.toDomainModel() = Area.ClimbCount(
  total = total,
  sport = sport,
  trad = trad,
  tr = tr,
  bouldering = bouldering,
)

internal fun RemoteArea.getClimbCountLocalModel() = LocalArea.ClimbCount(
  total = totalClimbs,
  sport = aggregate?.byDiscipline?.sport?.total ?: 0,
  trad = aggregate?.byDiscipline?.trad?.total ?: 0,
  tr = aggregate?.byDiscipline?.tr?.total ?: 0,
  bouldering = aggregate?.byDiscipline?.bouldering?.total ?: 0,
)
