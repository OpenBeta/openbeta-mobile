package io.openbeta.data.auth.remote

internal class FakeLogoutApi : LogoutApi {

  val logoutRequests = mutableListOf<LogoutRequest>()

  var error: Throwable? = null

  override suspend fun logout(
    contentType: String,
    body: LogoutRequest,
  ) {
    logoutRequests += body
    error?.let { throw it }
  }
}
