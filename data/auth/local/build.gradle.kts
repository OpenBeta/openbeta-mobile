plugins {
  alias(libs.plugins.openbeta.kmpLibrary)
}

kotlin {
  sourceSets {
    androidMain.dependencies {
      implementation(libs.koin.android)
    }
    commonMain.dependencies {
      api(libs.koin.core)

      implementation(libs.kvault)
    }
  }
}
