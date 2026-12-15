package io.openbeta.features.bookmarks

import androidx.lifecycle.compose.dropUnlessResumed
import io.openbeta.data.bookmark.BookmarkRepository
import io.openbeta.features.area.AreaScreen
import io.openbeta.features.climb.ClimbScreen
import io.openbeta.features.home.homeMenuPopTransition
import io.openbeta.features.home.homeMenuTransition
import io.openbeta.navigation.dropUnlessResumed
import io.openbeta.navigation.navDestination
import org.koin.compose.koinInject
import org.koin.core.parameter.parametersOf
import org.koin.dsl.module

internal val bookmarksModule = module {
  navDestination<BookmarksNavKey>(
    transition = homeMenuTransition,
    popTransition = homeMenuPopTransition,
  ) { _, backStack ->
    val navigator = BookmarksNavigator(
      onGoBack = dropUnlessResumed { backStack.removeLastOrNull() },
      onGoToArea = dropUnlessResumed { screen: AreaScreen -> backStack.add(screen) },
      onGoToClimb = dropUnlessResumed { screen: ClimbScreen -> backStack.add(screen) },
    )
    val uiModel = koinInject<BookmarksUiModel> { parametersOf(navigator) }

    BookmarksScreen(uiState = uiModel.produceState())
  }

  factory<BookmarksUiModel> { parameters ->
    BookmarksUiModel(
      navigator = parameters.get<BookmarksNavigator>(),
      bookmarkRepository = get<BookmarkRepository>(),
    )
  }
}
