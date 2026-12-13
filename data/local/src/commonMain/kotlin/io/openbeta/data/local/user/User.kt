package io.openbeta.data.local.user

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Database entity for the signed in user.
 *
 * @property id Unique id of the user.
 * @property name Full name of the user.
 * @property username Username of the user.
 * @property bio Bio the user wrote about themselves.
 * @property profileImage Url of the profile image of the user.
 */
@Entity(tableName = "user")
data class User(
  @PrimaryKey
  val id: String,
  val name: String,
  val username: String,
  val bio: String,
  val profileImage: String?,
)
