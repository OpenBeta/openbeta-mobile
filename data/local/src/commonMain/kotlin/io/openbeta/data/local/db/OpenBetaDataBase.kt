package io.openbeta.data.local.db

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import io.openbeta.data.local.area.Area
import io.openbeta.data.local.area.AreaDao
import io.openbeta.data.local.area.Child
import io.openbeta.data.local.bookmark.AreaBookmark
import io.openbeta.data.local.bookmark.AreaBookmarkDao
import io.openbeta.data.local.bookmark.ClimbBookmark
import io.openbeta.data.local.bookmark.ClimbBookmarkDao
import io.openbeta.data.local.climb.Climb
import io.openbeta.data.local.climb.ClimbDao
import io.openbeta.data.local.climb.Pitch
import io.openbeta.data.local.climbfilter.ClimbFilter
import io.openbeta.data.local.climbfilter.ClimbFilterDao
import io.openbeta.data.local.media.Image
import io.openbeta.data.local.media.ImageAreaCrossRef
import io.openbeta.data.local.media.ImageClimbCrossRef
import io.openbeta.data.local.media.ImageDao
import io.openbeta.data.local.user.User
import io.openbeta.data.local.user.UserDao

@Database(
  entities = [
    Area::class,
    AreaBookmark::class,
    Child::class,
    Climb::class,
    ClimbBookmark::class,
    ClimbFilter::class,
    Image::class,
    Image.Tag::class,
    ImageClimbCrossRef::class,
    ImageAreaCrossRef::class,
    Pitch::class,
    User::class,
  ],
  version = 3,
  exportSchema = true,
)
@TypeConverters(CommonTypeConverters::class)
@ConstructedBy(OpenBetaDatabaseConstructor::class)
internal abstract class OpenBetaDataBase : RoomDatabase() {

  abstract val areaDao: AreaDao

  abstract val areaBookmarkDao: AreaBookmarkDao

  abstract val climbDao: ClimbDao

  abstract val climbBookmarkDao: ClimbBookmarkDao

  abstract val climbFilterDao: ClimbFilterDao

  abstract val imageDao: ImageDao

  abstract val userDao: UserDao
}
