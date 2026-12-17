package io.openbeta.data.search

import kotlin.jvm.JvmName
import io.openbeta.data.local.download.DownloadedArea as LocalDownloadedArea
import io.openbeta.data.local.download.DownloadedClimb as LocalDownloadedClimb
import io.openbeta.data.remote.search.AreaSearchResult as RemoteAreaSearchResult
import io.openbeta.data.remote.search.ClimbSearchResult as RemoteClimbSearchResult

@JvmName("mapToDomainModelsClimbSearchResult")
internal fun List<RemoteClimbSearchResult>.mapToDomainModels() = map {
  it.toDomainModel()
}.toList()

internal fun RemoteClimbSearchResult.toDomainModel() = ClimbSearchResult(
  id = id,
  name = name,
  path = path.toList(),
  grade = grade,
  type = types.joinToString(", "),
)

@JvmName("mapToDomainModelsAreaSearchResult")
internal fun List<RemoteAreaSearchResult>.mapToDomainModels() = map {
  it.toDomainModel()
}.toList()

internal fun RemoteAreaSearchResult.toDomainModel() = AreaSearchResult(
  id = id,
  name = name,
  pathTokens = pathTokens.toList(),
  totalClimbs = totalClimbs,
)

internal fun LocalDownloadedArea.toAreaSearchResult() = AreaSearchResult(
  id = id,
  name = name,
  pathTokens = path.toList(),
  totalClimbs = totalClimbs,
)

internal fun LocalDownloadedClimb.toClimbSearchResult() = ClimbSearchResult(
  id = id,
  name = name,
  path = path.toList(),
  grade = grade.orEmpty(),
  type = types.joinToString(", ") { type -> type.filterNot { it == '_' }.lowercase() },
)
