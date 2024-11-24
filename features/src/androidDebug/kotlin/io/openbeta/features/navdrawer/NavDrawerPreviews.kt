package io.openbeta.features.navdrawer

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import io.openbeta.data.user.User
import io.openbeta.features.home.HomeActionHandler
import io.openbeta.ui.common.theme.OpenBetaTheme

@PreviewLightDark
@Composable
private fun SearchScreenNavDrawerPreview() = OpenBetaTheme {
  NavDrawer(
    actionHandler = object : HomeActionHandler {},
    viewState = NavDrawerViewState(version = "1.0.0"),
  )
}

@PreviewLightDark
@Composable
private fun SearchScreenAuthenticatedNavDrawerPreview() = OpenBetaTheme {
  NavDrawer(
    actionHandler = object : HomeActionHandler {},
    viewState = NavDrawerViewState(
      User(
        id = "",
        name = "Madam Honda",
        username = "madam.honda@gmail.com",
        bio = "",
        profileImage = "",
      ),
    ),
  )
}
