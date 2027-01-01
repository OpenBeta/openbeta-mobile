package io.openbeta.features.ticklist

import io.openbeta.data.tick.Tick
import io.openbeta.features.profile.ProfileNavKey

internal class TickListNavigator(
  private val onGoBack: () -> Unit,
  private val onGoToProfile: (ProfileNavKey) -> Unit,
) {
  fun goBack() = onGoBack()

  fun goToProfile(tick: Tick) = onGoToProfile(
    ProfileNavKey(
      userId = tick.userId,
      name = tick.userDisplayName.orEmpty(),
      username = tick.username,
      profileImage = tick.userAvatar,
    ),
  )
}
