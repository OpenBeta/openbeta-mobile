package io.openbeta.deeplink.di

import io.openbeta.deeplink.AuthCallbackHandler
import io.openbeta.deeplink.DeeplinkHandler
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val deeplinkModule = module {

  singleOf(::DeeplinkHandler)
  singleOf(::AuthCallbackHandler)
}
