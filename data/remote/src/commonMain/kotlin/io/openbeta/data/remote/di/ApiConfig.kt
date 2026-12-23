package io.openbeta.data.remote.di

import io.openbeta.data.remote.BuildKonfig

private const val PRODUCTION_API_URL = "https://api.openbeta.io/"
private const val PRODUCTION_CACHE_NAME = "apollo.db"
private const val LOCAL_CACHE_NAME = "apollo-local.db"

/**
 * The GraphQL server URL. Defaults to production unless set in `local.properties`.
 */
internal val apiServerUrl = BuildKonfig.OPENBETA_API_URL

/**
 * The name of the SQL normalized cache database. Non-production APIs use a separate database so that their data never
 * mixes with production data.
 */
internal val apiCacheName = if (apiServerUrl == PRODUCTION_API_URL) PRODUCTION_CACHE_NAME else LOCAL_CACHE_NAME
