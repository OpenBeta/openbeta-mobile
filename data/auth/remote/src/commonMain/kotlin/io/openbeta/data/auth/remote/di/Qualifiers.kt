package io.openbeta.data.auth.remote.di

import org.koin.core.qualifier.StringQualifier

val Auth0 = StringQualifier("auth0")
internal val Auth0Host = StringQualifier("auth0-host")
