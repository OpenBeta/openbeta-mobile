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
    val commonMain by getting {
      dependencies {
        api(compose.material3)
      }
    }
  }
}
