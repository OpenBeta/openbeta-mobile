package io.openbeta.data.auth.remote

internal const val AUTH0_URL = "https://auth.openbeta.io/"
internal const val AUTH0_CLIENT_ID = "REPLACE_WITH_AUTH0_CLIENT_ID"
internal const val AUTH0_REALM = "Username-Password-Authentication"
internal const val AUTH0_AUDIENCE = "https://api.openbeta.io"
internal const val AUTH0_SCOPE = "offline_access access_token_authz openid email profile read:current_user " +
  "create:current_user_metadata update:current_user_metadata read:stats update:area_attrs"
