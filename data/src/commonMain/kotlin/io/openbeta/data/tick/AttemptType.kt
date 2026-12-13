package io.openbeta.data.tick

import openbeta.data.generated.resources.Res
import openbeta.data.generated.resources.attempt_type_attempt
import openbeta.data.generated.resources.attempt_type_fell_hung
import openbeta.data.generated.resources.attempt_type_flash
import openbeta.data.generated.resources.attempt_type_french_free
import openbeta.data.generated.resources.attempt_type_onsight
import openbeta.data.generated.resources.attempt_type_pinkpoint
import openbeta.data.generated.resources.attempt_type_redpoint
import openbeta.data.generated.resources.attempt_type_send
import org.jetbrains.compose.resources.StringResource

/**
 * [AttemptType]s that apply to roped climbs.
 */
val RopedAttemptTypes = listOf(
  AttemptType.Onsight,
  AttemptType.Flash,
  AttemptType.Redpoint,
  AttemptType.Pinkpoint,
  AttemptType.FellHung,
)

/**
 * [AttemptType]s that apply to boulder problems.
 */
val BoulderingAttemptTypes = listOf(
  AttemptType.Flash,
  AttemptType.Send,
  AttemptType.Attempt,
)

/**
 * How a climb was ascended for a recorded tick.
 *
 * @property displayName Name of the attempt type to show to the user.
 */
@Suppress("UndocumentedPublicProperty")
enum class AttemptType(val displayName: StringResource) {
  Onsight(Res.string.attempt_type_onsight),
  Flash(Res.string.attempt_type_flash),
  Redpoint(Res.string.attempt_type_redpoint),
  Pinkpoint(Res.string.attempt_type_pinkpoint),
  FellHung(Res.string.attempt_type_fell_hung),
  FrenchFree(Res.string.attempt_type_french_free),
  Attempt(Res.string.attempt_type_attempt),
  Send(Res.string.attempt_type_send),
}
