package io.openbeta.features.downloads

import io.openbeta.features.area.AreaNavKey

internal class DownloadsNavigator(
  private val onGoBack: () -> Unit,
  private val onGoToArea: (AreaNavKey) -> Unit,
) {
  fun goBack() = onGoBack()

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
