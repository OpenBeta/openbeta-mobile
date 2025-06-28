package io.openbeta.ui.common.di

import dev.icerock.moko.permissions.ios.PermissionsController
import dev.icerock.moko.permissions.ios.PermissionsControllerProtocol
import io.openbeta.ui.common.appstore.AppStoreLauncher
import io.openbeta.ui.common.appstore.IosAppStoreLauncher
import io.openbeta.ui.common.email.EmailLauncher
import io.openbeta.ui.common.email.IosEmailLauncher
import io.openbeta.ui.common.map.IosMapLauncher
import io.openbeta.ui.common.map.MapLauncher
import io.openbeta.ui.common.permissions.MokoPermissionsService
import io.openbeta.ui.common.permissions.PermissionsService
import io.openbeta.ui.common.share.IosShareLauncher
import io.openbeta.ui.common.share.ShareLauncher
import io.openbeta.ui.common.snackbar.SnackbarManager
import io.openbeta.ui.common.systembar.SystemBarsController
import io.openbeta.ui.common.web.IosWebLauncher
import io.openbeta.ui.common.web.WebLauncher
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

actual val commonUiModule = module {

  singleOf(::IosAppStoreLauncher) bind AppStoreLauncher::class

  singleOf(::IosEmailLauncher) bind EmailLauncher::class

  singleOf(::IosWebLauncher) bind WebLauncher::class

  singleOf(::IosMapLauncher) bind MapLauncher::class

  singleOf(::IosShareLauncher) bind ShareLauncher::class

  single<PermissionsControllerProtocol> {
    PermissionsController()
  }

  singleOf(::MokoPermissionsService) bind PermissionsService::class

  singleOf(::SnackbarManager)

  singleOf(::SystemBarsController)
}
