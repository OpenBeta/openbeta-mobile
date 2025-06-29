package io.openbeta.features.climb

import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import io.openbeta.ui.common.theme.OpenBetaTheme
import kotlinx.collections.immutable.persistentListOf

@PreviewLightDark
@Composable
private fun LoadingPreview() = OpenBetaTheme {
  val climb = fakeClimbs[0]

  Surface {
    ClimbScreenScaffold(
      scrollable = false,
      path = climb.pathTokens,
      name = climb.name,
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
    ) {
      Content(
        viewState = ClimbViewState.Content(
          climb = fakeClimbs[0],
          isBookmarked = false,
          userLoggedIn = true,
        ),
        images = persistentListOf(),
      )
    }
  }
}
