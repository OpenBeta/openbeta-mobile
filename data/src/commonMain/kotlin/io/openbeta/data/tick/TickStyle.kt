package io.openbeta.data.tick

import io.openbeta.data.tick.TickStyle.Attempt
import io.openbeta.data.tick.TickStyle.Flash
import io.openbeta.data.tick.TickStyle.Follow
import io.openbeta.data.tick.TickStyle.Lead
import io.openbeta.data.tick.TickStyle.Send
import io.openbeta.data.tick.TickStyle.Solo
import io.openbeta.data.tick.TickStyle.TopRope
import openbeta.data.generated.resources.Res
import openbeta.data.generated.resources.boulder_tick_style_attempt
import openbeta.data.generated.resources.boulder_tick_style_flash
import openbeta.data.generated.resources.boulder_tick_style_send
import openbeta.data.generated.resources.roped_tick_style_follow
import openbeta.data.generated.resources.roped_tick_style_lead
import openbeta.data.generated.resources.roped_tick_style_solo
import openbeta.data.generated.resources.roped_tick_style_tr
import org.jetbrains.compose.resources.StringResource

val RopedStyles = listOf(
  Solo,
  Follow,
  TopRope,
  Lead,
)

val BoulderingStyles = listOf(
  Flash,
  Send,
  Attempt,
)

/**
 * Represents the style of climbing for a recorded tick.
 */
enum class TickStyle(val displayName: StringResource) {

  // Roped tick styles
  Solo(Res.string.roped_tick_style_solo),
  Follow(Res.string.roped_tick_style_follow),
  TopRope(Res.string.roped_tick_style_tr),
  Lead(Res.string.roped_tick_style_lead),

  // Bouldering tick styles
  Flash(Res.string.boulder_tick_style_flash),
  Send(Res.string.boulder_tick_style_send),
  Attempt(Res.string.boulder_tick_style_attempt),
}
