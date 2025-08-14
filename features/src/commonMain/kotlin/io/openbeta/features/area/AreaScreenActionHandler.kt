package io.openbeta.features.area

import io.openbeta.data.area.Area
import io.openbeta.data.media.Image

internal interface AreaScreenActionHandler {

  fun onBackClick() = Unit

  fun onHomeClick() = Unit

  fun onPathSectionClick(pathSection: String) = Unit

  fun onLocationClick() = Unit

  fun onViewOnMapClick() = Unit

  fun onBookmarkClick() = Unit

  fun onDownloadClick() = Unit

  fun onDismissRemoveDownloadDialog() = Unit

  fun onRemoveDownloadConfirmClick() = Unit

  fun onRemoveDownloadCancelClick() = Unit

  fun onShareClick() = Unit

  fun onOrganizationClick(organization: Area.Organization) = Unit

  fun onFilterClimbsClick() = Unit

  fun onClimbClick(id: String) = Unit

  fun onAreaClick(id: String) = Unit

  fun onShowAllImagesClick() = Unit

  fun onImageClick(index: Int) = Unit

  fun onImageTagClick(tag: Image.Tag) = Unit

  fun onRetryClick() = Unit
}
