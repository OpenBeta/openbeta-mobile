package io.openbeta.data.testfixtures.remote

import io.openbeta.data.remote.ClimbQuery
import io.openbeta.data.remote.fragment.AuthorMetadataFragment
import io.openbeta.data.remote.fragment.ClimbFragment
import io.openbeta.data.remote.fragment.GradesFragment
import io.openbeta.data.remote.fragment.RatingFragment
import io.openbeta.data.remote.fragment.TypeFragment
import io.openbeta.data.remote.type.SafetyEnum

/**
 * @return a [TypeFragment] where every discipline not passed in is unset.
 */
fun typeFragment(
  aid: Boolean? = null,
  bouldering: Boolean? = null,
  alpine: Boolean? = null,
  deepwatersolo: Boolean? = null,
  ice: Boolean? = null,
  mixed: Boolean? = null,
  sport: Boolean? = null,
  snow: Boolean? = null,
  tr: Boolean? = null,
  trad: Boolean? = null,
) = TypeFragment(
  __typename = "ClimbType",
  aid = aid,
  bouldering = bouldering,
  alpine = alpine,
  deepwatersolo = deepwatersolo,
  ice = ice,
  mixed = mixed,
  sport = sport,
  snow = snow,
  tr = tr,
  trad = trad,
)

/**
 * @return a [GradesFragment] with the given grades.
 */
fun gradesFragment(
  yds: String? = null,
  vscale: String? = null,
  french: String? = null,
  font: String? = null,
) = GradesFragment(
  __typename = "GradeType",
  french = french,
  font = font,
  vscale = vscale,
  yds = yds,
)

/**
 * @return an [AuthorMetadataFragment] with the given epoch millisecond timestamps.
 */
fun authorMetadataFragment(
  createdAt: Any? = 0L,
  updatedAt: Any? = 0L,
) = AuthorMetadataFragment(
  __typename = "AuthorMetadata",
  createdAt = createdAt,
  updatedAt = updatedAt,
)

/**
 * @return a [RatingFragment] with the given [average] and [count].
 */
fun ratingFragment(
  average: Double = 3.5,
  count: Int = 2,
) = RatingFragment(
  __typename = "ClimbRatingSummary",
  average = average,
  count = count,
)

/**
 * @return a [ClimbFragment] for a single pitch sport climb.
 */
fun climbFragment(
  uuid: String = "climb-id",
  name: String = "Climb",
  lat: Double? = 40.0,
  lng: Double? = -105.0,
  leftRightIndex: Int? = null,
  authorMetadata: AuthorMetadataFragment = authorMetadataFragment(),
  pathTokens: List<String>? = listOf("USA", "Colorado"),
  ancestors: List<String>? = listOf("usa-id", "colorado-id"),
  description: String? = "Description",
  location: String? = "Location",
  protection: String? = "Protection",
  length: Int = 30,
  boltsCount: Int? = 10,
  fa: String? = "FA",
  type: TypeFragment = typeFragment(sport = true),
  grades: GradesFragment? = gradesFragment(yds = "5.10a"),
  safety: SafetyEnum? = null,
  rating: RatingFragment? = null,
  pitches: List<ClimbFragment.Pitch?>? = null,
) = ClimbFragment(
  __typename = "Climb",
  uuid = uuid,
  metadata = ClimbFragment.Metadata(
    __typename = "ClimbMetadata",
    lat = lat,
    lng = lng,
    leftRightIndex = leftRightIndex,
  ),
  authorMetadata = ClimbFragment.AuthorMetadata(
    __typename = "AuthorMetadata",
    authorMetadataFragment = authorMetadata,
  ),
  name = name,
  pathTokens = pathTokens,
  ancestors = ancestors,
  content = ClimbFragment.Content(
    __typename = "Content",
    description = description,
    location = location,
    protection = protection,
  ),
  length = length,
  boltsCount = boltsCount,
  fa = fa,
  safety = safety,
  rating = rating?.let { fragment ->
    ClimbFragment.Rating(
      __typename = "ClimbRatingSummary",
      ratingFragment = fragment,
    )
  },
  type = ClimbFragment.Type(
    __typename = "ClimbType",
    typeFragment = type,
  ),
  grades = grades?.let { fragment ->
    ClimbFragment.Grades(
      __typename = "GradeType",
      gradesFragment = fragment,
    )
  },
  pitches = pitches,
)

/**
 * @return a [ClimbFragment.Pitch] of a multi-pitch climb.
 */
fun climbFragmentPitch(
  pitchNumber: Int = 1,
  description: String? = null,
  boltsCount: Int? = null,
  length: Int? = null,
  grades: GradesFragment? = null,
  type: TypeFragment? = null,
) = ClimbFragment.Pitch(
  __typename = "Pitch",
  description = description,
  boltsCount = boltsCount,
  grades = grades?.let { fragment ->
    ClimbFragment.Grades1(
      __typename = "GradeType",
      gradesFragment = fragment,
    )
  },
  length = length,
  pitchNumber = pitchNumber,
  type = type?.let { fragment ->
    ClimbFragment.Type1(
      __typename = "ClimbType",
      typeFragment = fragment,
    )
  },
  id = "pitch-$pitchNumber",
)

/**
 * @return the [ClimbQuery.Climb] for [climbFragment] that the signed in user gave [myRating] stars.
 */
fun climbQueryClimb(
  climbFragment: ClimbFragment = climbFragment(),
  myRating: Int? = null,
) = ClimbQuery.Climb(
  __typename = "Climb",
  uuid = climbFragment.uuid,
  myRating = myRating,
  climbFragment = climbFragment,
)
