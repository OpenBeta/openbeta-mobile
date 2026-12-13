package io.openbeta.util.coroutines.di

import org.koin.core.qualifier.StringQualifier

/**
 * Qualifier for the [kotlin.coroutines.CoroutineContext] of the main dispatcher.
 */
val MainContext = StringQualifier("main-context")

/**
 * Qualifier for the [kotlin.coroutines.CoroutineContext] of the io dispatcher.
 */
val IoContext = StringQualifier("io-context")

/**
 * Qualifier for the [kotlin.coroutines.CoroutineContext] of the default dispatcher.
 */
val DefaultContext = StringQualifier("default-context")

/**
 * Qualifier for the [kotlin.coroutines.CoroutineContext] of the unconfined dispatcher.
 */
val UnconfinedContext = StringQualifier("unconfined-context")
