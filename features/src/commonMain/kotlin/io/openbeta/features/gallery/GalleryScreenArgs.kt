package io.openbeta.features.gallery

enum class Source {
  Area,
  Climb,
}

internal data class GalleryScreenArgs(
  val id: String,
  val source: Source,
)
