package io.openbeta.data.auth.remote

import de.jensklingenberg.ktorfit.http.Body
import de.jensklingenberg.ktorfit.http.Header
import de.jensklingenberg.ktorfit.http.POST

/**
 * Api for revoking tokens when signing out.
 */
internal interface LogoutApi {

  @POST("api/mobile/logout")
  suspend fun logout(
    @Header("Content-Type")
    contentType: String = "application/json",
    @Body
    body: LogoutRequest,
  )
}
