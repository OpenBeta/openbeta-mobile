package io.openbeta.features.di

import io.openbeta.features.about.aboutModule
import io.openbeta.features.addimage.addImageModule
import io.openbeta.features.area.areaModule
import io.openbeta.features.bookmarks.bookmarksModule
import io.openbeta.features.climb.climbModule
import io.openbeta.features.downloads.downloadsModule
import io.openbeta.features.featureflags.featureFlagsModule
import io.openbeta.features.gallery.galleryModule
import io.openbeta.features.home.homeModule
import io.openbeta.features.imageviewer.imageViewerModule
import io.openbeta.features.logbook.logbookModule
import io.openbeta.features.map.mapModule
import io.openbeta.features.navdrawer.navDrawerModule
import io.openbeta.features.organization.organizationModule
import io.openbeta.features.profile.profileModule
import io.openbeta.features.search.searchModule
import io.openbeta.features.settings.settingsModule
import io.openbeta.features.signin.signInModule
import io.openbeta.features.tick.tickModule
import io.openbeta.features.ticklist.tickListModule
import org.koin.dsl.module

val featuresModule = module {

  includes(
    aboutModule,
    addImageModule,
    areaModule,
    bookmarksModule,
    climbModule,
    climbFilterModule,
    downloadsModule,
    featureFlagsModule,
    galleryModule,
    homeModule,
    imageViewerModule,
    logbookModule,
    mapModule,
    navDrawerModule,
    organizationModule,
    profileModule,
    searchModule,
    settingsModule,
    signInModule,
    tickModule,
    tickListModule,
  )
}
