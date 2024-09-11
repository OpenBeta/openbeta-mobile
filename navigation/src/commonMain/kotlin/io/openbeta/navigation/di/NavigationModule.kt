package io.openbeta.navigation.di

import io.openbeta.navigation.Navigator
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val navigationModule = module {

  singleOf(::Navigator)
}
