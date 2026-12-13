package io.openbeta.data.tick

import openbeta.data.generated.resources.Res
import openbeta.data.generated.resources.tick_style_aid
import openbeta.data.generated.resources.tick_style_boulder
import openbeta.data.generated.resources.tick_style_follow
import openbeta.data.generated.resources.tick_style_lead
import openbeta.data.generated.resources.tick_style_solo
import openbeta.data.generated.resources.tick_style_tr
import org.jetbrains.compose.resources.StringResource

/**
 * Represents the style of climbing for a recorded tick.
 *
 * @property displayName Name of the style to show to the user.
 */
@Suppress("UndocumentedPublicProperty")
enum class TickStyle(val displayName: StringResource) {
  Solo(Res.string.tick_style_solo),
  Follow(Res.string.tick_style_follow),
  TopRope(Res.string.tick_style_tr),
  Lead(Res.string.tick_style_lead),
  Aid(Res.string.tick_style_aid),
  Boulder(Res.string.tick_style_boulder),
}
