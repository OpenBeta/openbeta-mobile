package io.openbeta.features.bookmarks

import io.openbeta.features.home.homeMenuPopTransition
import io.openbeta.features.home.homeMenuTransition
import io.openbeta.navigation.navDestination
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

internal val bookmarksModule = module {
  navDestination<BookmarksScreen>(
    transition = homeMenuTransition,
    popTransition = homeMenuPopTransition,
  ) { navKey, _ -> navKey.Content() }

  viewModelOf(::BookmarksViewModel)
}
