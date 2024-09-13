package io.openbeta.features.climb

import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import io.openbeta.ui.common.theme.OpenBetaTheme

@PreviewLightDark
@Composable
private fun LoadingPreview() = OpenBetaTheme {
  Surface {
    val climb = fakeClimbs[0]
    Loading(
      viewState = ClimbViewState.Loading(
        name = climb.name,
        path = climb.pathTokens,
      ),
    )
  }
}

@PreviewLightDark
@Composable
private fun ClimbScreenPreview() = OpenBetaTheme {
  Content(
    climb = fakeClimbs[0],
    onPathSectionClick = { },
    onLocationClick = { },
    onShowAllImagesClick = { },
    onBookmarkClick = { },
    onShareClick = { },
    onImageClick = { },
  )
}
