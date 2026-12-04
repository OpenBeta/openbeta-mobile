@file:Suppress("detekt:UnusedImport") // Detekt for some reason thinks IO import is unused

package io.openbeta.util.coroutines.di

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import org.koin.dsl.module
import kotlin.coroutines.CoroutineContext

@Suppress("detekt:InjectDispatcher")
val coroutinesModule = module {

  single<CoroutineContext>(MainContext) { Dispatchers.Main }

  single<CoroutineContext>(IoContext) { Dispatchers.IO }

  single<CoroutineContext>(DefaultContext) { Dispatchers.Default }

  single<CoroutineContext>(UnconfinedContext) { Dispatchers.Unconfined }
}
