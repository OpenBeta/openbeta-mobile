package io.openbeta.features.tick

import kotlinx.serialization.KSerializer
import kotlinx.serialization.descriptors.buildClassSerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder

object TickDialogSerializer : KSerializer<TickDialog> {

  override val descriptor
    get() = buildClassSerialDescriptor("io.openbeta.features.tick.TickDialog")

  override fun serialize(encoder: Encoder, value: TickDialog) {
  }

  override fun deserialize(decoder: Decoder): TickDialog {
    return TickDialog(
      isEditing = false,
      tickId = null,
      date = 0,
      climbId = null,
      climbName = "",
      climbGrade = null,
      isBoulder = false,
      style = null,
      attemptType = null,
      notes = "",
    )
  }
}
