pluginManagement {
  includeBuild("build-logic")

  repositories {
    google()
    mavenCentral()
    gradlePluginPortal()

    maven("https://maven.pkg.jetbrains.space/public/p/compose/dev")
    maven("https://maven.pkg.jetbrains.space/public/p/compose/releases")
    maven("https://packages.jetbrains.team/maven/p/compose/dev")
    maven("https://packages.jetbrains.team/maven/p/compose/releases")
  }
}

plugins {
  id("org.gradle.toolchains.foojay-resolver-convention").version("1.0.0")
}

@Suppress("UnstableApiUsage")
dependencyResolutionManagement {
  repositories {
    google()
    mavenCentral()

    maven("https://maven.pkg.jetbrains.space/public/p/compose/dev")
    maven("https://maven.pkg.jetbrains.space/public/p/compose/releases")
    maven("https://packages.jetbrains.team/maven/p/compose/dev")
    maven("https://packages.jetbrains.team/maven/p/compose/releases")
    maven("https://oss.sonatype.org/content/repositories/snapshots/")
    maven("https://jogamp.org/deployment/maven")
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
  ":deeplink",
  ":feature-flags",
  ":features",
  ":file",
  ":location",
  ":navigation",
  ":network",
  ":notification",
  ":ui-common",
  ":util",
  ":util:common",
  ":util:coroutines",
  ":util:network",
)
