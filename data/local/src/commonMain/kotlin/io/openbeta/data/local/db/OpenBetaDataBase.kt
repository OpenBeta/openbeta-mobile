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
import io.openbeta.data.local.user.User
import io.openbeta.data.local.user.UserDao

@Database(
  entities = [
    Area::class,
    Child::class,
    Climb::class,
    Pitch::class,
    User::class,
  ],
  version = 1,
  exportSchema = false,
)
@TypeConverters(CommonTypeConverters::class)
@ConstructedBy(OpenBetaDatabaseConstructor::class)
internal abstract class OpenBetaDataBase : RoomDatabase() {

  abstract val areaDao: AreaDao

  abstract val climbDao: ClimbDao

  abstract val userDao: UserDao
}
