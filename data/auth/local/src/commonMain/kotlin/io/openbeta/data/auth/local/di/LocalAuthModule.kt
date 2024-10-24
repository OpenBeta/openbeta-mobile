package io.openbeta.data.auth.local.di

import io.openbeta.data.auth.local.TokensDataSource
import io.openbeta.data.auth.local.TokensKVault
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val localAuthModule = module {

  includes(kVaultModule)

  singleOf(::TokensKVault) bind TokensDataSource::class
}
