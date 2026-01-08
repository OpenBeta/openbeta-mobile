package io.openbeta.util.file

import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val androidImageMeasurerModule = module {

  singleOf(::AndroidImageMeasurer) bind ImageMeasurer::class
}
