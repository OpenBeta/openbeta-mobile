package io.openbeta.data.auth

import io.openbeta.data.auth.local.di.localAuthModule
import io.openbeta.data.auth.remote.di.remoteAuthModule
import org.koin.dsl.module

val authModule = module {
  includes(
    localAuthModule,
    remoteAuthModule,
  )
}
