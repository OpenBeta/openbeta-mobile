package io.openbeta.features.area

import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.paging.PagingData
import app.cash.paging.compose.collectAsLazyPagingItems
import io.openbeta.data.area.Area
import io.openbeta.data.media.Image
import io.openbeta.ui.common.theme.OpenBetaTheme
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.flow.MutableStateFlow

@PreviewLightDark
@Composable
private fun LoadingPreview() = OpenBetaTheme {
  Surface {
    AreaScreenScaffold(
      scrollable = false,
      name = "Lower Devil's Canyon",
      path = persistentListOf(
        "USA",
        "Arizona",
        "Central Arizona",
        "Queen Creek Canyon",
        "Lower Devil's Canyon",
      ),
      onBackClick = {},
      onHomeClick = {},
      onPathSectionClick = {},
    ) {
      Loading()
    }
  }
}

@PreviewLightDark
@Composable
private fun AreaScreenPreview(
  @PreviewParameter(AreaPreviewParameterProvider::class) area: Area,
) = OpenBetaTheme {
  val images = MutableStateFlow(PagingData.empty<Image>())
    .collectAsLazyPagingItems()
  Surface {
    AreaScreenScaffold(
      scrollable = true,
      path = area.path,
      name = area.name,
      onBackClick = {},
      onHomeClick = {},
      onPathSectionClick = {},
    ) {
      Content(
        viewState = AreaViewState.Content(
          area = area,
          isBookmarked = false,
        ),
        images = images,
        onUiAction = {},
      )
    }
  }
}

@PreviewLightDark
@Composable
private fun NetworkErrorPreview() = OpenBetaTheme {
  Surface {
    AreaScreenScaffold(
      scrollable = false,
      name = "Lower Devil's Canyon",
      path = persistentListOf(
        "USA",
        "Arizona",
        "Central Arizona",
        "Queen Creek Canyon",
        "Lower Devil's Canyon",
      ),
      onBackClick = {},
      onHomeClick = {},
      onPathSectionClick = {},
    ) {
      NetworkError(onUiAction = {})
    }
  }
}

@PreviewLightDark
@Composable
private fun UnknownErrorPreview() = OpenBetaTheme {
  Surface {
    AreaScreenScaffold(
      scrollable = false,
      name = "Lower Devil's Canyon",
      path = persistentListOf(
        "USA",
        "Arizona",
        "Central Arizona",
        "Queen Creek Canyon",
        "Lower Devil's Canyon",
      ),
      onBackClick = {},
      onHomeClick = {},
      onPathSectionClick = {},
    ) {
      UnknownError(onUiAction = {})
    }
  }
}
