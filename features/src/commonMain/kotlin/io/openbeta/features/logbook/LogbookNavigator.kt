package io.openbeta.features.logbook

import io.openbeta.data.tick.Tick
import io.openbeta.features.climb.ClimbNavKey
import io.openbeta.features.tick.TickNavKey

internal class LogbookNavigator(
  private val onGoBack: () -> Unit,
  private val onGoToClimb: (ClimbNavKey) -> Unit,
  private val onGoToTick: (TickNavKey) -> Unit,
) {
  fun goBack() = onGoBack()

  fun goToClimb(
    id: String,
    name: String,
    path: List<String>,
  ) = onGoToClimb(
    ClimbNavKey(
      id = id,
      name = name,
      path = path,
    ),
  )

  fun goToTick(tick: Tick) = onGoToTick(
    TickNavKey(
      isEditing = true,
      tickId = tick.id,
      date = tick.dateClimbed,
      climbId = tick.climbId,
      climbName = tick.name,
      climbGrade = tick.grade,
      isBoulder = tick.isBoulder,
      style = tick.style,
      attemptType = tick.attemptType,
      notes = tick.notes,
    ),
  )
}
