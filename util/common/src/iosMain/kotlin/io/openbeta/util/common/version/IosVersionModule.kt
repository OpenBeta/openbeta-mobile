package io.openbeta.util.common.version

import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val iosVersionModule = module {

  singleOf(::IosVersionProvider) bind VersionProvider::class
}
