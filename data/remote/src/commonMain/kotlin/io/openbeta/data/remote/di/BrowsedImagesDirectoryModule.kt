package io.openbeta.data.remote.di

import org.koin.core.module.Module
import org.koin.core.qualifier.named

internal val browsedImagesPath = named("browsed-images-path")

internal expect val browsedImagesDirectoryModule: Module
