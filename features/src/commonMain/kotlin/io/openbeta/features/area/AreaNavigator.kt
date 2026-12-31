package io.openbeta.features.area

import io.openbeta.data.media.MediaEntityType
import io.openbeta.features.addimage.AddImageNavKey
import io.openbeta.features.area.edit.EditAreaContentNavKey
import io.openbeta.features.area.edit.EditAreaContentType
import io.openbeta.features.climb.ClimbNavKey
import io.openbeta.features.imageviewer.ImageViewerNavKey
import io.openbeta.features.organization.OrganizationNavKey
import io.openbeta.features.imageviewer.Source as ImageViewerSource

@Suppress("detekt:LongParameterList")
internal class AreaNavigator(
  private val onGoBack: () -> Unit,
  private val onGoToHome: () -> Unit,
  private val onGoToArea: (AreaNavKey) -> Unit,
  private val onGoToClimb: (ClimbNavKey) -> Unit,
  private val onGoToOrganization: (OrganizationNavKey) -> Unit,
  private val onGoToClimbFilter: (Boolean) -> Unit,
  private val onGoToGallery: (String) -> Unit,
  private val onGoToAddImage: (AddImageNavKey) -> Unit,
  private val onGoToImageViewer: (ImageViewerNavKey) -> Unit,
  private val onGoToEditAreaContent: (EditAreaContentNavKey) -> Unit,
  private val onGoToDownloads: () -> Unit,
) {
  fun goBack() = onGoBack()

  fun goToHome() = onGoToHome()

  fun goToArea(
    id: String,
    name: String,
    path: List<String>,
  ) = onGoToArea(
    AreaNavKey(
      id = id,
      name = name,
      path = path,
    ),
  )

  fun goToClimb(
    id: String,
    name: String,
    path: List<String>,
  ) = onGoToClimb(
    ClimbNavKey(
      id = id,
      name = name,
      path = path,
    ),
  )

  fun goToOrganization(
    name: String,
    websiteUrl: String?,
    description: String?,
    facebookUrl: String?,
    instagramUrl: String?,
  ) = onGoToOrganization(
    OrganizationNavKey(
      name = name,
      websiteUrl = websiteUrl,
      description = description,
      facebookUrl = facebookUrl,
      instagramUrl = instagramUrl,
    ),
  )

  fun goToClimbFilter(isBoulderingArea: Boolean) = onGoToClimbFilter(isBoulderingArea)

  fun goToGallery(areaId: String) = onGoToGallery(areaId)

  fun goToAddImage(areaId: String) = onGoToAddImage(
    AddImageNavKey(
      entityId = areaId,
      entityType = MediaEntityType.Area,
    ),
  )

  fun goToImageViewer(
    areaId: String,
    index: Int,
  ) = onGoToImageViewer(
    ImageViewerNavKey(
      id = areaId,
      source = ImageViewerSource.Area.name,
      index = index,
    ),
  )

  fun goToEditAreaContent(
    areaId: String,
    content: String,
    type: EditAreaContentType,
  ) = onGoToEditAreaContent(
    EditAreaContentNavKey(
      id = areaId,
      content = content,
      type = type,
    ),
  )

  fun goToDownloads() = onGoToDownloads()
}
