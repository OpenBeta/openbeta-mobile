package io.openbeta.features.area

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import io.openbeta.ui.common.theme.OpenBetaTheme

@RequiresApi(Build.VERSION_CODES.O)
@PreviewLightDark
@Composable
private fun LoadingPreview() = OpenBetaTheme {
  val area = fakeAreas[0]

  Surface {
    AreaScreenScaffold(
      scrollable = false,
      path = area.path,
      name = area.name,
      onBackClick = { },
      onHomeClick = { },
      onPathSectionClick = { },
    ) {
      Loading()
    }
  }
}

@RequiresApi(Build.VERSION_CODES.O)
@PreviewLightDark
@Composable
private fun AreaWithChildrenPreview() = OpenBetaTheme {
  val area = fakeAreas[0]
  Surface {
    AreaScreenScaffold(
      scrollable = true,
      path = area.path,
      name = area.name,
      onBackClick = { },
      onHomeClick = { },
      onPathSectionClick = { },
    ) {
      Content(
        area = area,
        onLocationClick = { },
        onBookmarkClick = { },
        onDownloadClick = { },
        onShareClick = { },
        onOrganizationClick = { },
        onFilterClimbsClick = { },
        onClimbClick = { },
        onAreaClick = { },
        onShowAllImagesClick = { },
        onImageClick = { },
      )
    }
  }
}

@RequiresApi(Build.VERSION_CODES.O)
@PreviewLightDark
@Composable
private fun AreaWithClimbsPreview() = OpenBetaTheme {
  Surface {
    val area = fakeAreas[1]
    AreaScreenScaffold(
      scrollable = true,
      path = area.path,
      name = area.name,
      onBackClick = { },
      onHomeClick = { },
      onPathSectionClick = { },
    ) {
      Content(
        area = area,
        onLocationClick = { },
        onBookmarkClick = { },
        onDownloadClick = { },
        onShareClick = { },
        onOrganizationClick = { },
        onFilterClimbsClick = { },
        onClimbClick = { },
        onAreaClick = { },
        onShowAllImagesClick = { },
        onImageClick = { },
      )
    }
  }
}

@RequiresApi(Build.VERSION_CODES.O)
@PreviewLightDark
@Composable
private fun EmptyAreaPreview() = OpenBetaTheme {
  Surface {
    val area = fakeAreas[2]
    AreaScreenScaffold(
      scrollable = true,
      path = area.path,
      name = area.name,
      onBackClick = { },
      onHomeClick = { },
      onPathSectionClick = { },
    ) {
      Content(
        area = area,
        onLocationClick = { },
        onBookmarkClick = { },
        onDownloadClick = { },
        onShareClick = { },
        onOrganizationClick = { },
        onFilterClimbsClick = { },
        onClimbClick = { },
        onAreaClick = { },
        onShowAllImagesClick = { },
        onImageClick = { },
      )
    }
  }
}

@RequiresApi(Build.VERSION_CODES.O)
@PreviewLightDark
@Composable
private fun NetworkErrorPreview() = OpenBetaTheme {
  Surface {
    val area = fakeAreas[2]
    AreaScreenScaffold(
      scrollable = false,
      path = area.path,
      name = area.name,
      onBackClick = { },
      onHomeClick = { },
      onPathSectionClick = { },
    ) {
      NetworkError(
        onRetryClick = { },
      )
    }
  }
}

@RequiresApi(Build.VERSION_CODES.O)
@PreviewLightDark
@Composable
private fun UnknownErrorPreview() = OpenBetaTheme {
  Surface {
    val area = fakeAreas[2]
    AreaScreenScaffold(
      scrollable = false,
      path = area.path,
      name = area.name,
      onBackClick = { },
      onHomeClick = { },
      onPathSectionClick = { },
    ) {
      UnknownError(
        onRetryClick = { },
      )
    }
  }
}
