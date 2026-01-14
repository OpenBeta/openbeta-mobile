package io.openbeta.data.auth.remote.di

import org.koin.core.qualifier.StringQualifier

internal val Auth0Host = StringQualifier("auth0-host")
internal val Auth0HttpClient = StringQualifier("auth0-http-client")
internal val Auth0Ktorfit = StringQualifier("auth0-ktorfit")
