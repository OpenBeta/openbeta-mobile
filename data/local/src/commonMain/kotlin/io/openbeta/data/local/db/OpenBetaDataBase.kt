package io.openbeta.data.local.db

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import io.openbeta.data.local.area.Area
import io.openbeta.data.local.area.AreaDao
import io.openbeta.data.local.area.Child
import io.openbeta.data.local.climb.Climb
import io.openbeta.data.local.climb.ClimbDao
import io.openbeta.data.local.climb.Pitch

@Database(
  entities = [
    Area::class,
    Child::class,
    Climb::class,
    Pitch::class,
  ],
  version = 1,
  exportSchema = false,
)
@TypeConverters(CommonTypeConverters::class)
@ConstructedBy(OpenBetaDatabaseConstructor::class)
internal abstract class OpenBetaDataBase : RoomDatabase() {

  abstract val areaDao: AreaDao

  abstract val climbDao: ClimbDao
}
