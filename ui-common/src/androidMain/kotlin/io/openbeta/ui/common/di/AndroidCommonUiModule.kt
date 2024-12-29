package io.openbeta.ui.common.di

import dev.icerock.moko.permissions.PermissionsController
import io.openbeta.ui.common.appstore.AndroidAppStoreLauncher
import io.openbeta.ui.common.appstore.AppStoreLauncher
import io.openbeta.ui.common.email.AndroidEmailLauncher
import io.openbeta.ui.common.email.EmailLauncher
import io.openbeta.ui.common.intent.IntentLauncher
import io.openbeta.ui.common.map.AndroidMapLauncher
import io.openbeta.ui.common.map.MapLauncher
import io.openbeta.ui.common.permissions.MokoPermissionsService
import io.openbeta.ui.common.permissions.PermissionsService
import io.openbeta.ui.common.share.AndroidShareLauncher
import io.openbeta.ui.common.share.ShareLauncher
import io.openbeta.ui.common.snackbar.SnackbarManager
import io.openbeta.ui.common.systembar.SystemBarsController
import io.openbeta.ui.common.web.AndroidWebLauncher
import io.openbeta.ui.common.web.WebLauncher
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

actual val commonUiModule = module {

  singleOf(::IntentLauncher)

  singleOf(::AndroidWebLauncher) bind WebLauncher::class

  singleOf(::AndroidMapLauncher) bind MapLauncher::class

  singleOf(::AndroidShareLauncher) bind ShareLauncher::class

  single<PermissionsController> {
    PermissionsController(androidContext())
  }

  singleOf(::MokoPermissionsService) bind PermissionsService::class

  singleOf(::SnackbarManager)

  singleOf(::SystemBarsController)

  singleOf(::AndroidAppStoreLauncher) bind AppStoreLauncher::class

  singleOf(::AndroidEmailLauncher) bind EmailLauncher::class
}
