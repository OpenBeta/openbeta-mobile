package io.openbeta.data.auth.remote.di

import org.koin.core.qualifier.StringQualifier
import org.koin.core.qualifier.named

internal val Auth0Host = StringQualifier("auth0-host")

internal val Unauthenticated = named("Unauthenticated")
