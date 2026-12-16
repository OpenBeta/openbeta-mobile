package io.openbeta.features.search

import io.openbeta.features.area.AreaNavKey
import io.openbeta.features.climb.ClimbNavKey

internal class SearchNavigator(
  private val onGoToArea: (AreaNavKey) -> Unit,
  private val onGoToClimb: (ClimbNavKey) -> Unit,
) {
  fun goToArea(
    id: String,
    name: String,
    path: List<String>,
  ) = onGoToArea(
    AreaNavKey(
      id = id,
      name = name,
      path = path,
    ),
  )

  fun goToClimb(
    id: String,
    name: String,
    path: List<String>,
  ) = onGoToClimb(
    ClimbNavKey(
      id = id,
      name = name,
      path = path,
    ),
  )
}
