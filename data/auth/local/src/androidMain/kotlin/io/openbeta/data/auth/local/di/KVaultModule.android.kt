package io.openbeta.data.auth.local.di

import com.liftric.kvault.KVault
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module
import java.security.GeneralSecurityException

private const val KVAULT_FILE_NAME = "secure-shared-preferences"

internal actual val kVaultModule = module {

  single<KVault> {
    val context = androidContext()
    try {
      KVault(
        context = context,
        fileName = KVAULT_FILE_NAME,
      )
    } catch (_: GeneralSecurityException) {
      context.deleteSharedPreferences(KVAULT_FILE_NAME)
      KVault(
        context = context,
        fileName = KVAULT_FILE_NAME,
      )
    }
  }
}
