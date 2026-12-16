package io.openbeta.features.map

import io.openbeta.features.area.AreaNavKey

internal class CragMapNavigator(
  private val onGoToArea: (AreaNavKey) -> Unit,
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
}
