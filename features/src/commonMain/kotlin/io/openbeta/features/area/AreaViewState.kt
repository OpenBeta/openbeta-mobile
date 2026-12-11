package io.openbeta.features.area

import androidx.compose.runtime.Immutable
import io.openbeta.data.area.Area

internal sealed interface AreaViewState {

  val name: String
  val path: List<String>

  @Immutable
  data class Loading(
    override val name: String,
    override val path: List<String>,
  ) : AreaViewState

  @Immutable
  data class Content(
    val area: Area,
    // Climbs remaining after filtering
    val filteredClimbIds: List<String> = area.climbs.map { it.id },
    val isBookmarked: Boolean,
    val canEdit: Boolean = false,
    val canAddImage: Boolean = false,
    val showDownloadDialog: Boolean = false,
    val downloadImagesChecked: Boolean = true,
    override val name: String = area.name,
    override val path: List<String> = area.path,
  ) : AreaViewState

  @Immutable
  data class NetworkError(
    override val name: String,
    override val path: List<String>,
  ) : AreaViewState

  @Immutable
  data class UnknownError(
    override val name: String,
    override val path: List<String>,
  ) : AreaViewState
}
