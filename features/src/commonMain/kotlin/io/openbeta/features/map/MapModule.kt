package io.openbeta.features.map

import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

internal val mapModule = module {

  singleOf<MapController>(::MapController)
}
