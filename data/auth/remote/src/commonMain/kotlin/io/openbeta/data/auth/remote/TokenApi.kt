package io.openbeta.data.auth.remote

import de.jensklingenberg.ktorfit.http.Field
import de.jensklingenberg.ktorfit.http.FormUrlEncoded
import de.jensklingenberg.ktorfit.http.POST

private const val PASSWORD_GRANT_TYPE = "password"
private const val REFRESH_GRANT_TYPE = "refresh_token"

private val scopes: String
  get() = listOf(
    "openid",
    "profile",
    "email",
    // Allows for refresh_token to be returned
    "offline_access",
    // Custom scope for modifying OpenBeta data
    "builder:dashboard",
  ).joinToString(" ")

/**
 * Api for authentication and refreshing of tokens
 */
internal interface TokenApi {

  @Suppress("detekt:LongParameterList")
  @FormUrlEncoded
  @POST("oauth/token")
  suspend fun getToken(
    @Field("grant_type")
    grantType: String = PASSWORD_GRANT_TYPE,
    @Field("username")
    username: String,
    @Field("password")
    password: String,
    @Field("audience")
    audience: String = BuildKonfig.AUTH0_AUDIENCE,
    @Field("scope")
    scope: String = scopes,
    @Field("client_id")
    clientId: String = BuildKonfig.AUTH0_CLIENT_ID,
    @Field("client_secret")
    clientSecret: String = BuildKonfig.AUTH0_CLIENT_SECRET,
  ): TokenResponse

  @FormUrlEncoded
  @POST("oauth/token")
  suspend fun refreshToken(
    @Field("grant_type")
    grantType: String = REFRESH_GRANT_TYPE,
    @Field("client_id")
    clientId: String = BuildKonfig.AUTH0_CLIENT_ID,
    @Field("refresh_token")
    refreshToken: String,
  ): TokenResponse
}
