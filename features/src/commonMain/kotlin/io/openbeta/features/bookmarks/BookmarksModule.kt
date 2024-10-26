package io.openbeta.features.bookmarks

import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

internal val bookmarksModule = module {

  viewModelOf(::BookmarksViewModel)
}
