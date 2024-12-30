package io.openbeta.data.area

import io.openbeta.data.remote.fragment.AreaFragment
import kotlinx.collections.immutable.toImmutableList
import kotlin.jvm.JvmName

@JvmName("remoteOrganizationsToDomainModels")
internal fun List<AreaFragment.Organization?>.toDomainModels() = filterNotNull().map { it.toDomainModel() }
  .toImmutableList()

private fun AreaFragment.Organization.toDomainModel() = Area.Organization(
  id = orgId.toString(),
  name = displayName,
  website = content?.website,
  description = content?.description,
  facebookUrl = content?.facebookLink,
  instagramUrl = content?.instagramLink,
)
