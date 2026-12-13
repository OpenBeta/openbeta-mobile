plugins {
  alias(libs.plugins.openbeta.androidLibrary)
  alias(libs.plugins.openbeta.kotlinMultiplatform)
}

kotlin {
  sourceSets {
    commonMain {
      dependencies {
        api(libs.kotlin.stdlib)
        api(libs.kotlinx.coroutines.core)
        api(libs.koin.core)
      }
    }
  }
}
