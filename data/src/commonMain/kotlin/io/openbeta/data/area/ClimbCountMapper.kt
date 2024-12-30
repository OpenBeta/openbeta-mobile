package io.openbeta.data.area

import io.openbeta.data.remote.fragment.AreaFragment as RemoteArea

internal fun RemoteArea.getClimbCountDomainModel() = Area.ClimbCount(
  total = totalClimbs,
  sport = aggregate?.byDiscipline?.sport?.total ?: 0,
  trad = aggregate?.byDiscipline?.trad?.total ?: 0,
  tr = aggregate?.byDiscipline?.tr?.total ?: 0,
  bouldering = aggregate?.byDiscipline?.bouldering?.total ?: 0,
)
