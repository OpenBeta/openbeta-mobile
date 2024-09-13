package io.openbeta.features.di

import io.openbeta.features.area.areaModule
import io.openbeta.features.climb.climbModule
import io.openbeta.features.search.searchModule
import org.koin.dsl.module

val featuresModule = module {

  includes(
    areaModule,
    climbModule,
    searchModule,
  )
}
