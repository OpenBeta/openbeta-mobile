package io.openbeta.data.climb

import com.apollographql.apollo.api.Optional
import io.openbeta.data.remote.type.DisciplineType
import io.openbeta.data.remote.fragment.TypeFragment as RemoteType

internal fun RemoteType.toDomainModels(): List<Type> {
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

  return types.toList()
}

internal fun List<Type>.toInput() = DisciplineType(
  trad = Optional.present(Type.TRAD in this),
  sport = Optional.present(Type.SPORT in this),
  bouldering = Optional.present(Type.BOULDERING in this),
  deepwatersolo = Optional.present(Type.DEEP_WATER_SOLO in this),
  alpine = Optional.present(Type.ALPINE in this),
  snow = Optional.present(Type.SNOW in this),
  ice = Optional.present(Type.ICE in this),
  mixed = Optional.present(Type.MIXED in this),
  aid = Optional.present(Type.AID in this),
  tr = Optional.present(Type.TR in this),
)

internal fun String.toType() = Type.valueOf(this)

/**
 * @return the [Type]s with the given names.
 */
fun List<String>.toTypes() = map { it.toType() }.toList()
