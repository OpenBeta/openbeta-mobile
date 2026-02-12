package io.openbeta.features.about

internal sealed interface AboutUiAction {
  data object BackClick : AboutUiAction

  data object InstagramClick : AboutUiAction

  data object DiscordClick : AboutUiAction

  data object GithubClick : AboutUiAction

  data object DonateClick : AboutUiAction
}
