package io.openbeta.features.imageviewer

enum class Source {
  Area,
  Climb,
}

internal data class ImageViewerScreenArgs(
  val id: String,
  val source: Source,
  val index: Int,
)
