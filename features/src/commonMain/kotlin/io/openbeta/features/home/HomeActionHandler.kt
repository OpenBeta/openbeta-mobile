package io.openbeta.features.home

import io.openbeta.features.navdrawer.NavDrawerActionHandler

internal interface HomeActionHandler : NavDrawerActionHandler {

  fun onMenuClick() = Unit

  fun onBackClick() = Unit

  fun onClearClick() = Unit

  fun onSearchQueryChange(query: String) = Unit

  fun onSearchExpandedChange(expanded: Boolean) = Unit

  fun onSearch(query: String) = Unit

  fun onAreaFilterClick() = Unit

  fun onClimbFilterClick() = Unit

  fun onAreaSearchResultClick(id: String) = Unit

  fun onClimbSearchResultClick(id: String) = Unit

  fun onSearchHistoryEntryClick(entry: String) = Unit

  fun onRetryClick() = Unit

  fun onCragMapAreaClicked(jsonString: String) = Unit

  fun onBottomSheetAreaClicked(id: String) = Unit
}
