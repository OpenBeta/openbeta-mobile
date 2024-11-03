package io.openbeta.features.imageviewer

import androidx.compose.runtime.Immutable
import io.openbeta.data.media.Image
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

@Immutable
internal sealed interface ImageViewerViewState {

  val uiVisible: Boolean

  @Immutable
  data class Loading(
    override val uiVisible: Boolean = true,
  ) : ImageViewerViewState

  @Immutable
  data class Content(
    val index: Int,
    val images: ImmutableList<Image> = persistentListOf(),
    override val uiVisible: Boolean = true,
  ) : ImageViewerViewState
}
