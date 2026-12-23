package io.openbeta.features.downloads

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import io.openbeta.data.area.DownloadedArea

private val atlantis = DownloadedArea(
  id = "1",
  name = "Atlantis",
  path = listOf("USA", "Arizona", "Central Arizona", "Queen Creek Canyon", "Atlantis"),
  imageByteSum = 125_000_000L,
  includesImages = true,
)

private val lowerDevilsCanyon = DownloadedArea(
  id = "2",
  name = "Lower Devil's Canyon",
  path = listOf("USA", "Arizona", "Central Arizona", "Queen Creek Canyon", "Lower Devils Canyon"),
  imageByteSum = 0L,
  includesImages = false,
)

internal class DownloadsPreviewParameterProvider : PreviewParameterProvider<DownloadsUiState> {

  override val values: Sequence<DownloadsUiState> = sequenceOf(
    DownloadsContent.Loading,
    DownloadsContent.Loaded(),
    DownloadsContent.Loaded(
      areas = listOf(
        atlantis,
        lowerDevilsCanyon,
      ),
    ),
    DownloadsContent.Loaded(
      areas = listOf(
        atlantis,
        lowerDevilsCanyon,
      ),
      areaPendingDelete = atlantis,
    ),
    DownloadsContent.Error,
  ).map { content ->
    DownloadsUiState(
      content = content,
      onAction = {},
    )
  }
}
