package io.openbeta.features.home

import io.openbeta.features.area.AreaNavKey

internal class HomeNavigator(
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
