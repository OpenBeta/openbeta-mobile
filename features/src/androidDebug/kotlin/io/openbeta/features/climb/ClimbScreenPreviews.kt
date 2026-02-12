package io.openbeta.features.climb

import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.paging.PagingData
import app.cash.paging.compose.collectAsLazyPagingItems
import io.openbeta.data.climb.Climb
import io.openbeta.data.media.Image
import io.openbeta.ui.common.theme.OpenBetaTheme
import kotlinx.coroutines.flow.MutableStateFlow

@PreviewLightDark
@Composable
private fun LoadingPreview(
  @PreviewParameter(ClimbPreviewParameterProvider::class) climb: Climb,
) = OpenBetaTheme {
  Surface {
    ClimbScreenScaffold(
      scrollable = false,
      path = climb.pathTokens,
      name = climb.name,
      onBackClick = {},
      onPathSectionClick = {},
    ) {
      Loading()
    }
  }
}

@PreviewLightDark
@Composable
private fun ClimbScreenPreview(
  @PreviewParameter(ClimbPreviewParameterProvider::class) climb: Climb,
) = OpenBetaTheme {
  val images = MutableStateFlow(PagingData.empty<Image>())
    .collectAsLazyPagingItems()

  Surface {
    ClimbScreenScaffold(
      scrollable = false,
      path = climb.pathTokens,
      name = climb.name,
      onBackClick = {},
      onPathSectionClick = {},
    ) {
      Content(
        viewState = ClimbViewState.Content(
          climb = climb,
          isBookmarked = false,
          isUserLoggedIn = true,
          canEdit = true,
        ),
        images = images,
        onUiAction = {},
      )
    }
  }
}
