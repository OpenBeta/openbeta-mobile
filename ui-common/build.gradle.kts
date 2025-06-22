plugins {
  id("io.openbeta.androidLibrary")
  id("io.openbeta.kotlinMultiplatform")
  alias(libs.plugins.compose)
  alias(libs.plugins.compose.compiler)
}

android {
  namespace = "io.openbeta.ui.common"

  buildFeatures {
    compose = true
  }
}

kotlin {
  sourceSets {
    androidMain.dependencies {
      api(project.dependencies.platform(libs.koin.bom))

      api(libs.koin.android)
    }
    commonMain.dependencies {
      api(project.dependencies.platform(libs.koin.bom))

      api(compose.runtime)
      api(libs.kotlin.stdlib)
      api(libs.koin.core)
      api(libs.koin.compose)

      api(project(":data"))
      api(project(":util:common"))
      api(compose.components.resources)
      api(compose.foundation)
      api(compose.material3)
      api(compose.ui)
      api(libs.moko.permissions)
      implementation(libs.moko.permissions.location)
    }
  }
}
