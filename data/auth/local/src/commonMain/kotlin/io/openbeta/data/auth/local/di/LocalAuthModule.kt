package io.openbeta.data.auth.local.di

import com.liftric.kvault.KVault
import io.openbeta.data.auth.local.TokensDataSource
import io.openbeta.data.auth.local.TokensKVault
import io.openbeta.util.coroutines.di.IoContext
import org.koin.dsl.module
import kotlin.coroutines.CoroutineContext

val localAuthModule = module {

  includes(kVaultModule)

  single<TokensDataSource> {
    TokensKVault(
      kVault = get<KVault>(),
      coroutineContext = get<CoroutineContext>(IoContext),
    )
  }
}
