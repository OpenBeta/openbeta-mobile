package io.openbeta.data.climb

import io.openbeta.data.remote.type.SafetyEnum

internal fun SafetyEnum.toDomainModel() = Safety.entries.find { safety ->
  safety.name.equals(
    other = rawValue,
    ignoreCase = true,
  )
}

internal fun String.withSafety(safety: Safety?) = listOfNotNull(this, safety?.displayName).joinToString(" ")
