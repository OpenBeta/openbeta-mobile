package io.openbeta.notification.di

import io.openbeta.notification.banner.BannerManager
import io.openbeta.notification.snackbar.SnackbarManager
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val notificationModule = module {

  singleOf(::BannerManager)

  singleOf(::SnackbarManager)
}
