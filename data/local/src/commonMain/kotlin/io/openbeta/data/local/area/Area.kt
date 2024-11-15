package io.openbeta.data.local.area

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.Junction
import androidx.room.PrimaryKey
import androidx.room.Relation
import io.openbeta.data.local.climb.Climb
import io.openbeta.data.local.climb.Location
import io.openbeta.data.local.media.Image
import io.openbeta.data.local.media.ImageAreaCrossRef
import io.openbeta.data.local.media.ImageWithTags

@Entity(tableName = "areas")
data class Area(
  @PrimaryKey
  val id: String,
  @Embedded
  val metadata: MetaData,
  val name: String,
  val description: String,
  val path: List<String>,
  val ancestorIds: List<String>,
  val gradeMap: Map<String, Int>,
  @Embedded
  val location: Location,
  @Embedded
  val climbCount: ClimbCount,
) {

  data class ClimbCount(
    val total: Int,
    val sport: Int,
    val trad: Int,
    val tr: Int,
    val bouldering: Int,
  )

  data class MetaData(
    val createdAt: Long,
    val updatedAt: Long,
    val isLeaf: Boolean,
    val leftRightIndex: Int?,
  )

  data class Climb(
    val id: String,
    val name: String,
    val grade: String?,
    val types: List<String>,
    val numberOfPitches: Int,
    val leftRightIndex: Int?,
  )
}

@Entity(tableName = "area_children")
data class Child(
  @PrimaryKey
  val id: String,
  val areaId: String,
  val name: String,
  val totalClimbs: Int,
  val numberOfChildren: Int,
  val leftRightIndex: Int?,
)

data class AreaWithClimbsChildrenAndImages(
  @Embedded
  val area: Area,
  @Relation(
    parentColumn = "id",
    entityColumn = "areaId",
  )
  val children: List<Child>,
  @Relation(
    entity = Climb::class,
    parentColumn = "id",
    entityColumn = "areaId",
  )
  val climbs: List<Area.Climb>,
  @Relation(
    parentColumn = "id",
    entityColumn = "url",
    entity = Image::class,
    associateBy = Junction(ImageAreaCrossRef::class),
  )
  val images: List<ImageWithTags>,
)
