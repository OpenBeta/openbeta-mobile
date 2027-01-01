package io.openbeta.data.testfixtures.remote

import io.openbeta.data.remote.AreaQuery
import io.openbeta.data.remote.fragment.AreaFragment
import io.openbeta.data.remote.fragment.AuthorMetadataFragment
import io.openbeta.data.remote.fragment.BulkAreaFragment
import io.openbeta.data.remote.fragment.ClimbFragment
import io.openbeta.data.remote.fragment.GradesFragment
import io.openbeta.data.remote.fragment.RatingFragment
import io.openbeta.data.remote.fragment.TypeFragment
import io.openbeta.data.remote.type.SafetyEnum

/**
 * @return an [AreaFragment] for a crag with no climbs.
 */
fun areaFragment(
  uuid: String = "area-id",
  areaName: String = "Area",
  imageByteSum: Int = 0,
  description: String? = "Description",
  areaLocation: String? = "Location",
  pathTokens: List<String?> = listOf("USA", "Colorado"),
  ancestors: List<String?> = listOf("usa-id", "colorado-id"),
  authorMetadata: AuthorMetadataFragment = authorMetadataFragment(),
  lat: Double? = 40.0,
  lng: Double? = -105.0,
  leaf: Boolean = true,
  leftRightIndex: Int? = null,
  polygon: List<List<Double?>?>? = null,
  aggregate: AreaFragment.Aggregate? = null,
  totalClimbs: Int = 0,
  climbs: List<AreaFragment.Climb?>? = null,
  organizations: List<AreaFragment.Organization?>? = null,
) = AreaFragment(
  __typename = "Area",
  uuid = uuid,
  areaName = areaName,
  imageByteSum = imageByteSum,
  content = AreaFragment.Content(
    __typename = "AreaContent",
    description = description,
    areaLocation = areaLocation,
  ),
  pathTokens = pathTokens,
  ancestors = ancestors,
  authorMetadata = AreaFragment.AuthorMetadata(
    __typename = "AuthorMetadata",
    authorMetadataFragment = authorMetadata,
  ),
  metadata = AreaFragment.Metadata(
    __typename = "AreaMetadata",
    lng = lng,
    lat = lat,
    isBoulder = null,
    leaf = leaf,
    leftRightIndex = leftRightIndex,
    polygon = polygon,
  ),
  aggregate = aggregate,
  totalClimbs = totalClimbs,
  climbs = climbs,
  organizations = organizations,
)

/**
 * @return an [AreaFragment.Aggregate] with the given climb counts.
 */
fun areaFragmentAggregate(
  byGrade: Map<String?, Int?> = emptyMap(),
  sport: Int? = null,
  trad: Int? = null,
  tr: Int? = null,
  bouldering: Int? = null,
) = AreaFragment.Aggregate(
  __typename = "AggregateType",
  byGrade = byGrade.map { (label, count) ->
    AreaFragment.ByGrade(
      __typename = "CountByGroupType",
      count = count,
      label = label,
    )
  },
  byDiscipline = AreaFragment.ByDiscipline(
    __typename = "CountByDisciplineType",
    sport = sport?.let { total ->
      AreaFragment.Sport(
        __typename = "DisciplineStatsType",
        total = total,
      )
    },
    tr = tr?.let { total ->
      AreaFragment.Tr(
        __typename = "DisciplineStatsType",
        total = total,
      )
    },
    trad = trad?.let { total ->
      AreaFragment.Trad(
        __typename = "DisciplineStatsType",
        total = total,
      )
    },
    bouldering = bouldering?.let { total ->
      AreaFragment.Bouldering(
        __typename = "DisciplineStatsType",
        total = total,
      )
    },
  ),
)

/**
 * @return an [AreaFragment.Climb] for a single pitch sport climb.
 */
fun areaFragmentClimb(
  uuid: String = "climb-id",
  name: String = "Climb",
  grades: GradesFragment? = gradesFragment(yds = "5.10a"),
  safety: SafetyEnum? = null,
  rating: RatingFragment? = null,
  type: TypeFragment = typeFragment(sport = true),
  numberOfPitches: Int? = null,
  leftRightIndex: Int? = null,
) = AreaFragment.Climb(
  __typename = "Climb",
  uuid = uuid,
  name = name,
  safety = safety,
  rating = rating?.let { fragment ->
    AreaFragment.Rating(
      __typename = "ClimbRatingSummary",
      ratingFragment = fragment,
    )
  },
  grades = grades?.let { fragment ->
    AreaFragment.Grades(
      __typename = "GradeType",
      gradesFragment = fragment,
    )
  },
  type = AreaFragment.Type(
    __typename = "ClimbType",
    typeFragment = type,
  ),
  pitches = numberOfPitches?.let { count ->
    List(count) { index ->
      AreaFragment.Pitch(
        __typename = "Pitch",
        id = "$uuid-pitch-$index",
      )
    }
  },
  metadata = AreaFragment.Metadata1(
    __typename = "ClimbMetadata",
    leftRightIndex = leftRightIndex,
  ),
)

/**
 * @return an [AreaFragment.Organization] with the given links.
 */
fun areaFragmentOrganization(
  orgId: Any = "org-id",
  displayName: String = "Organization",
  description: String? = null,
  website: String? = null,
  facebookLink: String? = null,
  instagramLink: String? = null,
) = AreaFragment.Organization(
  __typename = "Organization",
  content = AreaFragment.Content1(
    __typename = "OrganizationContent",
    description = description,
    website = website,
    facebookLink = facebookLink,
    instagramLink = instagramLink,
  ),
  displayName = displayName,
  orgId = orgId,
)

/**
 * @return the [AreaQuery.Area] for [areaFragment] with the given [children].
 */
fun areaQueryArea(
  areaFragment: AreaFragment = areaFragment(),
  children: List<AreaQuery.Child?>? = null,
) = AreaQuery.Area(
  __typename = "Area",
  children = children,
  uuid = areaFragment.uuid,
  areaFragment = areaFragment,
)

/**
 * @return an [AreaQuery.Child] with [numberOfChildren] sub-areas of its own.
 */
fun areaQueryChild(
  uuid: String = "child-id",
  areaName: String = "Child",
  totalClimbs: Int = 0,
  numberOfChildren: Int? = null,
  leftRightIndex: Int? = null,
) = AreaQuery.Child(
  __typename = "Area",
  uuid = uuid,
  areaName = areaName,
  totalClimbs = totalClimbs,
  children = numberOfChildren?.let { count ->
    List(count) { index ->
      AreaQuery.Child1(
        __typename = "Area",
        uuid = "$uuid-child-$index",
      )
    }
  },
  metadata = AreaQuery.Metadata(
    __typename = "AreaMetadata",
    leftRightIndex = leftRightIndex,
  ),
)

/**
 * @return the [BulkAreaFragment] for [areaFragment] with the given [climbs].
 */
fun bulkAreaFragment(
  areaFragment: AreaFragment = areaFragment(),
  climbs: List<ClimbFragment> = emptyList(),
) = BulkAreaFragment(
  __typename = "Area",
  children = null,
  climbs = climbs.map { climbFragment ->
    BulkAreaFragment.Climb(
      __typename = "Climb",
      uuid = climbFragment.uuid,
      climbFragment = climbFragment,
    )
  },
  uuid = areaFragment.uuid,
  areaFragment = areaFragment,
)
