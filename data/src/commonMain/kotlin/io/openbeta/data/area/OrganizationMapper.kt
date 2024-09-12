package io.openbeta.data.area

import io.openbeta.data.remote.AreaQuery
import kotlinx.collections.immutable.toImmutableList
import kotlin.jvm.JvmName

@JvmName("remoteOrganizationsToDomainModels")
internal fun List<AreaQuery.Organization?>.toDomainModels() = filterNotNull().map { it.toDomainModel() }
  .toImmutableList()

private fun AreaQuery.Organization.toDomainModel() = Area.Organization(
  id = orgId.toString(),
  name = displayName,
  website = content?.website,
  description = content?.description,
  facebookUrl = content?.facebookLink,
  instagramUrl = content?.instagramLink,
)
