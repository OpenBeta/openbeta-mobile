package io.openbeta.features.imageviewer

enum class Source {
  Area,
  Climb,
  User,
}

internal data class ImageViewerScreenArgs(
  val id: String,
  val source: Source,
  val index: Int,
)
