package io.openbeta.data.media

/**
 * An image uploaded by a user.
 *
 * @property id Unique id of the image.
 * @property url Full url of the image in its original size.
 * @property mediumUrl Full url of a smaller version of the image, for showing it in part of the screen.
 * @property userId Id of the user who uploaded the image.
 * @property userDisplayName Full name of the user who uploaded the image, or null if they haven't set one.
 * @property username Username of the user who uploaded the image.
 * @property userAvatar Url of the profile image of the user who uploaded the image.
 * @property description Plain text description written by the uploader, or null if there is none.
 * @property tags Climbs and areas the image is tagged with.
 */
data class Image(
  val id: String,
  val url: String,
  val mediumUrl: String,
  val userId: String,
  val userDisplayName: String?,
  val username: String,
  val userAvatar: String?,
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
   * @property path Names of the areas from the root area down to the tagged area, or to the parent area of the tagged
   * climb.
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
    }
  }
}
