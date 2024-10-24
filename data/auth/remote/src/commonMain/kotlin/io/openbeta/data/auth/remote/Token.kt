package io.openbeta.data.auth.remote

data class Token(
  val accessToken: String,
  val refreshToken: String,
  val idToken: String,
)
