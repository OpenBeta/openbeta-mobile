package io.openbeta.features.about

internal interface AboutActionHandler {
  fun onBackClick() = Unit

  fun onInstagramClick() = Unit

  fun onDiscordClick() = Unit

  fun onGithubClick() = Unit

  fun onDonateClick() = Unit
}
