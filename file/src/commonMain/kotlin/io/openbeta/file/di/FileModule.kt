package io.openbeta.file.di

import io.openbeta.file.FileKitFilePickerController
import io.openbeta.file.FilePickerController
import io.openbeta.util.coroutines.di.IoContext
import org.koin.dsl.module
import kotlin.coroutines.CoroutineContext

val fileModule = module {

  single<FilePickerController> {
    FileKitFilePickerController(
      coroutineContext = get<CoroutineContext>(IoContext),
    )
  }
}
