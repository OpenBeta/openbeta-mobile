package io.openbeta.data.local.di

import org.koin.core.qualifier.StringQualifier

internal val DatabasePath = StringQualifier("database-path")
internal val DatabaseFileName = StringQualifier("database-file-name")
internal val PreferencesFileName = StringQualifier("preferences-file-name")
internal val PreferencesPath = StringQualifier("preferences-path")
internal val FeatureFlagPreferences = StringQualifier("feature-flag-preferences")
