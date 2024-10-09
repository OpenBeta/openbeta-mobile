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
    commonMain {
      dependencies {
        api(compose.runtime)
        api(libs.kotlin.stdlib)

        implementation(compose.components.resources)
        implementation(compose.foundation)
        implementation(compose.material3)
        implementation(compose.ui)
      }
    }
  }
}
