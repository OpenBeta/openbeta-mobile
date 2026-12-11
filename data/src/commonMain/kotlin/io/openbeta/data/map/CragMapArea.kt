package io.openbeta.data.map

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

data class CragMapArea(
  val id: String,
  val name: String,
  val path: List<String>,
  val description: String,
  val climbs: List<Climb>,
) {

  @Serializable
  data class Content(
    @SerialName("description")
    val description: String = "",
  )

  @Serializable
  data class Climb(
    @SerialName("name")
    val name: String,
    @SerialName("grade")
    val grade: Grade = Grade(),
    @SerialName("discipline")
    val discipline: Discipline = Discipline(),
  ) {

    @Serializable
    data class Grade(
      @SerialName("yds")
      val yds: String? = null,
      @SerialName("vscale")
      val vScale: String? = null,
    )

    @Serializable
    data class Discipline(
      @SerialName("bouldering")
      val bouldering: Boolean? = null,
    )

    private val gradeText = if (discipline.bouldering == true) grade.vScale else grade.yds
    val title = if (gradeText != null) "$name • $gradeText" else name
  }
}
