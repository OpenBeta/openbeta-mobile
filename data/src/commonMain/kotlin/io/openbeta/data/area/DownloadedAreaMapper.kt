package io.openbeta.data.area

import io.openbeta.data.local.download.DownloadedArea

internal fun Area.toDownloadedArea() = DownloadedArea(
  id = id,
  name = name,
  path = path,
  ancestorIds = ancestorIds,
)
