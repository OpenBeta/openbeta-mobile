pluginManagement {
  includeBuild("build-logic")

  repositories {
    google()
    mavenCentral()
    gradlePluginPortal()
  }
}

plugins {
  id("com.android.settings").version("9.5.3")
  id("org.gradle.toolchains.foojay-resolver-convention").version("1.0.0")
}

android {
  compileSdk {
    version = release(37) {
      minorApiLevel = 2
    }
  }
  minSdk = 28
  targetSdk = 37
}

@Suppress("UnstableApiUsage")
dependencyResolutionManagement {
  repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)

  repositories {
    google()
    mavenCentral()
  }
}

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

rootProject.name = "OpenBeta"

include(
  ":android",
  ":android:baselineprofile",
  ":common",
  ":data",
  ":data:auth",
  ":data:auth:local",
  ":data:auth:remote",
  ":data:local",
  ":data:remote",
  ":data:testFixtures",
  ":deeplink",
  ":feature-flags",
  ":features",
  ":features:testFixtures",
  ":file",
  ":location",
  ":navigation",
  ":network",
  ":notification",
  ":ui-common",
  ":util:common",
  ":util:coroutines",
  ":util:network",
)
