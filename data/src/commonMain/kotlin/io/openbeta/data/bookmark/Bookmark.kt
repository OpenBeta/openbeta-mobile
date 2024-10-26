package io.openbeta.data.bookmark

import androidx.compose.runtime.Immutable
import kotlinx.collections.immutable.ImmutableList

sealed interface Bookmark {

  @Immutable
  data class AreaBookmark(
    val id: String,
    val name: String,
    val path: ImmutableList<String>,
  ) : Bookmark {

    val pathText = path.drop(1).joinToString(" / ")
  }

  @Immutable
  data class ClimbBookmark(
    val id: String,
    val name: String,
    val path: ImmutableList<String>,
    val grade: String?,
    val types: ImmutableList<String>,
  ) : Bookmark {

    val pathText = path.drop(1).joinToString(" / ")

    val typesText = types.joinToString { ", " }
    val subtitle = listOf(grade ?: "", typesText)
      .filter { it.isNotEmpty() }
      .joinToString(" • ")
  }
}
