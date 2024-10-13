package io.openbeta.features.climb

import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import io.openbeta.ui.common.theme.OpenBetaTheme

@PreviewLightDark
@Composable
private fun LoadingPreview() = OpenBetaTheme {
  val climb = fakeClimbs[0]

  Surface {
    ClimbScreenScaffold(
      scrollable = false,
      path = climb.pathTokens,
      name = climb.name,
      onBackClick = { },
      onPathSectionClick = { },
    ) {
      Loading()
    }
  }
}

@PreviewLightDark
@Composable
private fun ClimbScreenPreview() = OpenBetaTheme {
  val climb = fakeClimbs[0]

  Surface {
    ClimbScreenScaffold(
      scrollable = false,
      path = climb.pathTokens,
      name = climb.name,
      onBackClick = { },
      onPathSectionClick = { },
    ) {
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
  }
}
