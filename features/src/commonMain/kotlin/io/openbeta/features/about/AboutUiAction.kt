package io.openbeta.features.about

import io.openbeta.ui.common.uimodel.UiAction

internal sealed interface AboutUiAction : UiAction {
  data object BackClick : AboutUiAction

  data object InstagramClick : AboutUiAction

  data object DiscordClick : AboutUiAction

  data object GithubClick : AboutUiAction

  data object DonateClick : AboutUiAction
}
