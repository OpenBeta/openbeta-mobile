package io.openbeta.data.tick

import openbeta.data.generated.resources.Res
import openbeta.data.generated.resources.attempt_type_fell_hung
import openbeta.data.generated.resources.attempt_type_flash
import openbeta.data.generated.resources.attempt_type_onsight
import openbeta.data.generated.resources.attempt_type_pinkpoint
import openbeta.data.generated.resources.attempt_type_redpoint
import org.jetbrains.compose.resources.StringResource

enum class AttemptType(val displayName: StringResource) {
  Onsight(Res.string.attempt_type_onsight),
  Flash(Res.string.attempt_type_flash),
  Redpoint(Res.string.attempt_type_redpoint),
  Pinkpoint(Res.string.attempt_type_pinkpoint),
  FellHung(Res.string.attempt_type_fell_hung),
}
