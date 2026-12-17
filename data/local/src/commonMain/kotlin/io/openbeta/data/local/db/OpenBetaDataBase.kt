package io.openbeta.data.local.db

import androidx.room.AutoMigration
import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import io.openbeta.data.local.bookmark.AreaBookmark
import io.openbeta.data.local.bookmark.AreaBookmarkDao
import io.openbeta.data.local.bookmark.ClimbBookmark
import io.openbeta.data.local.bookmark.ClimbBookmarkDao
import io.openbeta.data.local.climbfilter.ClimbFilter
import io.openbeta.data.local.climbfilter.ClimbFilterDao
import io.openbeta.data.local.download.DownloadSearchDao
import io.openbeta.data.local.download.DownloadedArea
import io.openbeta.data.local.download.DownloadedAreaDao
import io.openbeta.data.local.download.DownloadedClimb
import io.openbeta.data.local.user.User
import io.openbeta.data.local.user.UserDao

@Database(
  entities = [
    AreaBookmark::class,
    ClimbBookmark::class,
    ClimbFilter::class,
    DownloadedArea::class,
    DownloadedClimb::class,
    User::class,
  ],
  version = 7,
  exportSchema = true,
  autoMigrations = [
    AutoMigration(
      from = 6,
      to = 7,
    ),
  ],
)
@TypeConverters(CommonTypeConverters::class)
@ConstructedBy(OpenBetaDatabaseConstructor::class)
internal abstract class OpenBetaDataBase : RoomDatabase() {

  abstract val areaBookmarkDao: AreaBookmarkDao

  abstract val climbBookmarkDao: ClimbBookmarkDao

  abstract val climbFilterDao: ClimbFilterDao

  abstract val downloadedAreaDao: DownloadedAreaDao

  abstract val downloadSearchDao: DownloadSearchDao

  abstract val userDao: UserDao
}
