package io.openbeta.data.media

data class Image(
  val id: String,
  val url: String,
  val username: String,
  val userId: String,
  val tags: List<Tag>,
) {

  data class Tag(
    val id: String,
    val targetId: String,
    val type: Type,
    val name: String,
    val path: List<String>,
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
