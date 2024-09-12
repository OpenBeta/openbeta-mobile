package io.openbeta.data.local.db

import androidx.room.RoomDatabaseConstructor

@Suppress("NO_ACTUAL_FOR_EXPECT", "EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")
internal expect object OpenBetaDatabaseConstructor : RoomDatabaseConstructor<OpenBetaDataBase> {
  override fun initialize(): OpenBetaDataBase
}
