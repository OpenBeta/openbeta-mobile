package io.openbeta.data.user

import androidx.compose.runtime.Immutable

@Immutable
data class User(
  val id: String,
  val name: String,
  val username: String,
  val email: String,
  val bio: String,
  val profileImage: String,
)
