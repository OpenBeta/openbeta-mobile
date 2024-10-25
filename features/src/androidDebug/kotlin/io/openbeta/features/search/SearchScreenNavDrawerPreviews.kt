package io.openbeta.features.search

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import io.openbeta.data.user.User
import io.openbeta.ui.common.theme.OpenBetaTheme

@PreviewLightDark
@Composable
private fun SearchScreenNavDrawerPreview() = OpenBetaTheme {
  SearchScreenNavDrawer(
    actionHandler = object : SearchScreenActionHandler {},
    viewState = NavDrawerViewState(),
  )
}

@PreviewLightDark
@Composable
private fun SearchScreenAuthenticatedNavDrawerPreview() = OpenBetaTheme {
  SearchScreenNavDrawer(
    actionHandler = object : SearchScreenActionHandler {},
    viewState = NavDrawerViewState(
      User(
        id = "",
        name = "Madam Honda",
        username = "madam.honda@gmail.com",
        bio = "",
        profileImage = "",
        email = "madam.honda@gmail.com",
      ),
    ),
  )
}
