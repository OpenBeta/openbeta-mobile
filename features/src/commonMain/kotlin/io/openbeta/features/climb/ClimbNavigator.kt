package io.openbeta.features.climb

import io.openbeta.features.area.AreaNavKey
import io.openbeta.features.climb.edit.EditClimbContentNavKey
import io.openbeta.features.climb.edit.EditClimbContentType
import io.openbeta.features.climb.edit.EditClimbDetailsNavKey
import io.openbeta.features.imageviewer.ImageViewerNavKey
import io.openbeta.features.tick.TickNavKey
import io.openbeta.util.common.date.toLong
import io.openbeta.util.common.date.today
import io.openbeta.features.imageviewer.Source as ImageViewerSource

@Suppress("detekt:LongParameterList")
internal class ClimbNavigator(
  private val onGoBack: () -> Unit,
  private val onGoToTick: (TickNavKey) -> Unit,
  private val onGoToTickList: (String) -> Unit,
  private val onGoToArea: (AreaNavKey) -> Unit,
  private val onGoToGallery: (String) -> Unit,
  private val onGoToImageViewer: (ImageViewerNavKey) -> Unit,
  private val onGoToEditClimbContent: (EditClimbContentNavKey) -> Unit,
  private val onGoToEditClimbDetails: (EditClimbDetailsNavKey) -> Unit,
) {
  fun goBack() = onGoBack()

  fun goToTick(
    climbId: String,
    climbName: String,
    climbGrade: String?,
    isBoulder: Boolean,
  ) = onGoToTick(
    TickNavKey(
      isEditing = false,
      date = today().toLong(),
      climbId = climbId,
      climbName = climbName,
      climbGrade = climbGrade,
      isBoulder = isBoulder,
    ),
  )

  fun goToTickList(climbId: String) = onGoToTickList(climbId)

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

  fun goToGallery(climbId: String) = onGoToGallery(climbId)

  fun goToImageViewer(
    climbId: String,
    index: Int,
  ) = onGoToImageViewer(
    ImageViewerNavKey(
      id = climbId,
      source = ImageViewerSource.Climb.name,
      index = index,
    ),
  )

  fun goToEditClimbContent(
    climbId: String,
    content: String,
    type: EditClimbContentType,
  ) = onGoToEditClimbContent(
    EditClimbContentNavKey(
      id = climbId,
      content = content,
      type = type,
    ),
  )

  fun goToEditClimbDetails(
    climbId: String,
    height: Int?,
    pitchCount: Int,
    isBoulder: Boolean,
  ) = onGoToEditClimbDetails(
    EditClimbDetailsNavKey(
      id = climbId,
      height = height,
      pitchCount = pitchCount,
      isBoulder = isBoulder,
    ),
  )
}
