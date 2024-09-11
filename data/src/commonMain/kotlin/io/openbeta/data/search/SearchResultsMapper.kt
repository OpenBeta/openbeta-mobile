package io.openbeta.data.search

import kotlinx.collections.immutable.toImmutableList
import kotlin.jvm.JvmName
import io.openbeta.data.remote.search.AreaSearchResult as RemoteAreaSearchResult
import io.openbeta.data.remote.search.ClimbSearchResult as RemoteClimbSearchResult

@JvmName("mapToDomainModelsClimbSearchResult")
internal fun List<RemoteClimbSearchResult>.mapToDomainModels() = map {
  it.toDomainModel()
}.toImmutableList()

@JvmName("toDomainModelClimbSearchResult")
internal fun RemoteClimbSearchResult.toDomainModel() = ClimbSearchResult(
  id = id,
  name = name,
  pathTokens = pathTokens.toImmutableList(),
  grade = grade,
  type = types.firstOrNull() ?: "",
)

@JvmName("mapToDomainModelsAreaSearchResult")
internal fun List<RemoteAreaSearchResult>.mapToDomainModels() = map {
  it.toDomainModel()
}.toImmutableList()

@JvmName("toDomainModelAreaSearchResult")
internal fun RemoteAreaSearchResult.toDomainModel() = AreaSearchResult(
  id = id,
  name = name,
  pathTokens = pathTokens.toImmutableList(),
  totalClimbs = totalClimbs,
)
