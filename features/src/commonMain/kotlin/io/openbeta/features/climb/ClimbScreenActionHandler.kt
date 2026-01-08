package io.openbeta.features.climb

internal interface ClimbScreenActionHandler {

  fun onBackClick() = Unit

  fun onPathSectionClick(pathSection: String) = Unit

  fun onLocationClick() = Unit

  fun onShowAllImagesClick() = Unit

  fun onTickClick() = Unit

  fun onEditDescriptionClick() = Unit

  fun onViewTicksClick() = Unit

  fun onBookmarkClick() = Unit

  fun onShareClick() = Unit

  fun onImageClick(index: Int) = Unit

  fun onRetryClick() = Unit
}
