package io.openbeta.data.climb

import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import io.openbeta.data.remote.fragment.TypeFragment as RemoteType

internal fun RemoteType.toDomainModels(): ImmutableList<Type> {
  val types = mutableListOf<Type>()

  if (bouldering == true) types.add(Type.BOULDERING)
  if (alpine == true) types.add(Type.ALPINE)
  if (deepwatersolo == true) types.add(Type.DEEP_WATER_SOLO)
  if (ice == true) types.add(Type.ICE)
  if (mixed == true) types.add(Type.MIXED)
  if (snow == true) types.add(Type.SNOW)
  if (sport == true) types.add(Type.SPORT)
  if (trad == true) types.add(Type.TRAD)
  if (tr == true) types.add(Type.TR)
  if (aid == true) types.add(Type.AID)

  return types.toImmutableList()
}

internal fun RemoteType.toLocalModels(): List<String> = toDomainModels()
  .map { it.toString() }

internal fun String.toType() = Type.valueOf(this)

fun List<String>.toTypes() = map { it.toType() }.toImmutableList()
