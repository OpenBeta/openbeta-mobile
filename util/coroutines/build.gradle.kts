plugins {
  alias(libs.plugins.openbeta.androidLibrary)
  alias(libs.plugins.openbeta.kotlinMultiplatform)
}

kotlin {
  sourceSets {
    commonMain.dependencies {
      api(libs.koin.core)
      api(libs.kotlinx.coroutines.core)
    }
  }
}
