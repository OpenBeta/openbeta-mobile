package io.openbeta.data.media

import androidx.compose.runtime.Immutable
import kotlinx.collections.immutable.ImmutableList

@Immutable
data class Image(
  val url: String,
  val username: String,
  val userId: String,
  val tags: ImmutableList<Tag>,
) {

  @Immutable
  data class Tag(
    val id: String,
    val targetId: String,
    val type: Type,
    val name: String,
    val path: ImmutableList<String>,
  ) {

    enum class Type {
      Climb,
      Area,
      ;

      companion object {

        fun fromTypeInt(typeInt: Int) = when (typeInt) {
          0 -> Climb
          1 -> Area
          else -> throw IllegalArgumentException("Unknown tag type $typeInt")
        }
      }
    }
  }
}
