package io.openbeta.data.local.user

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user")
data class User(
  @PrimaryKey
  val id: String,
  val name: String,
  val username: String,
  val email: String,
  val bio: String,
  val profileImage: String,
)
