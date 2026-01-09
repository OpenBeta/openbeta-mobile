package io.openbeta.features.climb

internal interface ClimbScreenActionHandler {

  fun onBackClick() = Unit

  fun onPathSectionClick(pathSection: String) = Unit

  fun onLocationClick() = Unit

  fun onEditDescriptionClick() = Unit

  fun onEditLocationClick() = Unit

  fun onEditProtectionClick() = Unit

  fun onShowAllImagesClick() = Unit

  fun onTickClick() = Unit

  fun onViewTicksClick() = Unit

  fun onBookmarkClick() = Unit

  fun onShareClick() = Unit

  fun onImageClick(index: Int) = Unit

  fun onAddImageClick() = Unit

  fun onRetryClick() = Unit
}
