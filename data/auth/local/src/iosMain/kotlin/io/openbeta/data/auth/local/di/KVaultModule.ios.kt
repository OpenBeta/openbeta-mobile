package io.openbeta.data.auth.local.di

import com.liftric.kvault.KVault
import org.koin.dsl.module

internal actual val kVaultModule = module {

  single<KVault> { KVault() }
}
