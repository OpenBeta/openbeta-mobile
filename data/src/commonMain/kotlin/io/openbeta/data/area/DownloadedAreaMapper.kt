package io.openbeta.data.area

import io.openbeta.data.local.download.DownloadedArea as LocalDownloadedArea

internal fun Area.toDownloadedArea() = LocalDownloadedArea(
  id = id,
  name = name,
  path = path,
  ancestorIds = ancestorIds,
)

internal fun LocalDownloadedArea.toDomainModel() = DownloadedArea(
  id = id,
  name = name,
  path = path.toList(),
)
