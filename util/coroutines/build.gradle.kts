plugins {
  alias(libs.plugins.openbeta.kmpLibrary)
}

kotlin {
  sourceSets {
    commonMain.dependencies {
      api(libs.koin.core)
      api(libs.kotlinx.coroutines.core)
    }
  }
}
