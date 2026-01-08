package io.openbeta.util.file

import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val iosImageMeasurerModule = module {

  singleOf(::IosImageMeasurer) bind ImageMeasurer::class
}
