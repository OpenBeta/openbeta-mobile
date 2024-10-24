package io.openbeta.data.local.user

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy.Companion.REPLACE
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
internal interface UserDao {

  @Query("SELECT * FROM user LIMIT 1")
  fun getUser(): Flow<User?>

  @Insert(onConflict = REPLACE)
  suspend fun putUser(user: User)

  @Query("DELETE FROM user")
  suspend fun deleteUser()
}
