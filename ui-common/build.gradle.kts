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

      implementation(project(":data"))
      implementation(project(":util:common"))
      implementation(compose.components.resources)
      implementation(compose.foundation)
      implementation(compose.material3)
      implementation(compose.ui)
      implementation(libs.moko.permissions)
      implementation(libs.moko.permissions.location)
    }
  }
}
