package io.openbeta.features.testfixtures

import io.openbeta.data.climb.Climb
import io.openbeta.data.climb.Pitch
import io.openbeta.data.climb.Type
import io.openbeta.data.location.Location

/**
 * @return a [Climb] for a single pitch sport climb.
 */
fun climb(
  id: String = "climb",
  name: String = "Climb",
  pathTokens: List<String> = listOf("USA", "Colorado", "Area"),
  ancestorIds: List<String> = listOf("usa", "colorado", "area"),
  location: Location? = Location(
    latitude = 40.0,
    longitude = -105.0,
  ),
  description: Climb.Description = Climb.Description(
    general = "Description",
    location = "Location",
    protection = "Protection",
  ),
  length: Int? = null,
  boltCount: Int? = null,
  types: List<Type> = listOf(Type.SPORT),
  grade: String? = "5.9",
  userRating: Int? = null,
  pitches: List<Pitch> = emptyList(),
) = Climb(
  id = id,
  metadata = Climb.Metadata(
    leftRightIndex = null,
    createdAt = null,
    updatedAt = null,
  ),
  name = name,
  pathTokens = pathTokens,
  location = location,
  ancestorIds = ancestorIds,
  description = description,
  length = length,
  boltCount = boltCount,
  fa = "",
  types = types,
  grade = grade,
  safety = null,
  rating = null,
  userRating = userRating,
  pitches = pitches,
)
