package io.openbeta.data.bookmark

import io.openbeta.data.climb.Type

sealed interface Bookmark {

  data class AreaBookmark(
    val id: String,
    val name: String,
    val path: List<String>,
  ) : Bookmark {

    val pathText = path.drop(1).joinToString(" / ")
  }

  data class ClimbBookmark(
    val id: String,
    val name: String,
    val path: List<String>,
    val grade: String?,
    val types: List<Type>,
  ) : Bookmark {

    val pathText = path.drop(1).joinToString(" / ")
  }
}
