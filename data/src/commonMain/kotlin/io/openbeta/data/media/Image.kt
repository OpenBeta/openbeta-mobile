package io.openbeta.data.media

/**
 * An image uploaded by a user.
 *
 * @property id Unique id of the image.
 * @property url Full url of the image.
 * @property username Username of the user who uploaded the image.
 * @property userId Id of the user who uploaded the image.
 * @property description Plain text description written by the uploader, or null if there is none.
 * @property tags Climbs and areas the image is tagged with.
 */
data class Image(
  val id: String,
  val url: String,
  val username: String,
  val userId: String,
  val description: String?,
  val tags: List<Tag>,
) {

  /**
   * A climb or area an [Image] is tagged with.
   *
   * @property id Unique id of the tag.
   * @property targetId Id of the tagged climb or area.
   * @property type Whether the tag is for a climb or area.
   * @property name Display name of the tagged climb or area.
   * @property path Names of the areas from the root area down to the tagged climb or area.
   */
  data class Tag(
    val id: String,
    val targetId: String,
    val type: Type,
    val name: String,
    val path: List<String>,
  ) {

    /**
     * Type of entity a [Tag] is for.
     */
    @Suppress("UndocumentedPublicProperty")
    enum class Type {
      Climb,
      Area,
      ;

      companion object {

        /**
         * @return the [Type] for the integer tag type used by the api.
         *
         * @throws IllegalArgumentException if [typeInt] is not a known tag type.
         */
        fun fromTypeInt(typeInt: Int) = when (typeInt) {
          0 -> Climb
          1 -> Area
          else -> throw IllegalArgumentException("Unknown tag type $typeInt")
        }
      }
    }
  }
}
