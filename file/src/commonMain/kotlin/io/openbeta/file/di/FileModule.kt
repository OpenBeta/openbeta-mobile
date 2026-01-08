package io.openbeta.file.di

import io.openbeta.file.FileKitFilePickerController
import io.openbeta.file.FilePickerController
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val fileModule = module {

  singleOf(::FileKitFilePickerController) bind FilePickerController::class
}
