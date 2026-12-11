package io.openbeta.data.bookmark

import io.openbeta.data.area.Area
import io.openbeta.data.bookmark.Bookmark.AreaBookmark
import io.openbeta.data.bookmark.Bookmark.ClimbBookmark
import io.openbeta.data.climb.Climb
import io.openbeta.data.climb.Type
import io.openbeta.data.local.bookmark.AreaBookmark as LocalAreaBookmark
import io.openbeta.data.local.bookmark.ClimbBookmark as LocalClimbBookmark

internal fun Area.toBookmark() = LocalAreaBookmark(
  id = id,
  name = name,
  path = path,
)

internal fun Climb.toBookmark() = LocalClimbBookmark(
  id = id,
  name = name,
  path = pathTokens,
  grade = grade,
  types = types.map { it.toString() }
    .toList(),
)

internal fun LocalAreaBookmark.toDomainModel() = AreaBookmark(
  id = id,
  name = name,
  path = path.toList(),
)

internal fun LocalClimbBookmark.toDomainModel() = ClimbBookmark(
  id = id,
  name = name,
  path = path.toList(),
  grade = grade,
  types = types.map { Type.valueOf(it) }.toList(),
)
