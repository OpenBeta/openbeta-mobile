plugins {
  id("io.openbeta.androidLibrary")
  id("io.openbeta.kotlinMultiplatform")
  alias(libs.plugins.compose)
  alias(libs.plugins.compose.compiler)
  alias(libs.plugins.kotlin.serialization)
  alias(libs.plugins.ksp)
  alias(libs.plugins.ktorfit)
}

// TODO: Remove workaround once Foso/Ktorfit#1010 issue is resolved.
// Tracked by https://github.com/OpenBeta/openbeta-mobile/issues/845
ktorfit {
  compilerPluginVersion.set("2.3.3")
}

android {
  namespace = "io.openbeta.data"

  buildFeatures {
    compose = true
  }
}

kotlin {
  sourceSets {
    commonMain.dependencies {
      api(project.dependencies.platform(libs.koin.bom))

      api(libs.compose.runtime)
      api(libs.koin.core)
      api(libs.kotlinx.collections.immutable)
      api(libs.kotlinx.coroutines.core)
      api(libs.kotlinx.datetime)
      api(libs.kotlinx.serialization)
      api(libs.paging.common)

      implementation(project(":data:auth:local"))
      implementation(project(":data:auth:remote"))
      implementation(project(":data:local"))
      implementation(project(":data:remote"))
      implementation(project(":notification"))
      implementation(project(":util:coroutines"))
      implementation(libs.apollo.api)
      implementation(libs.compose.components.resources)
    }
  }
}
