package io.openbeta.data.local.db

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import io.openbeta.data.local.area.DownloadedArea
import io.openbeta.data.local.area.DownloadedAreaDao
import io.openbeta.data.local.bookmark.AreaBookmark
import io.openbeta.data.local.bookmark.AreaBookmarkDao
import io.openbeta.data.local.bookmark.ClimbBookmark
import io.openbeta.data.local.bookmark.ClimbBookmarkDao
import io.openbeta.data.local.climbfilter.ClimbFilter
import io.openbeta.data.local.climbfilter.ClimbFilterDao
import io.openbeta.data.local.media.Image
import io.openbeta.data.local.media.ImageDao
import io.openbeta.data.local.user.User
import io.openbeta.data.local.user.UserDao

@Database(
  entities = [
    AreaBookmark::class,
    ClimbBookmark::class,
    ClimbFilter::class,
    DownloadedArea::class,
    Image::class,
    Image.Tag::class,
    User::class,
  ],
  version = 5,
  exportSchema = true,
)
@TypeConverters(CommonTypeConverters::class)
@ConstructedBy(OpenBetaDatabaseConstructor::class)
internal abstract class OpenBetaDataBase : RoomDatabase() {

  abstract val areaBookmarkDao: AreaBookmarkDao

  abstract val climbBookmarkDao: ClimbBookmarkDao

  abstract val climbFilterDao: ClimbFilterDao

  abstract val downloadedAreaDao: DownloadedAreaDao

  abstract val imageDao: ImageDao

  abstract val userDao: UserDao
}
