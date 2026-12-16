plugins {
  alias(libs.plugins.openbeta.kmpLibrary)
}

kotlin {
  sourceSets {
    commonMain.dependencies {
      api(libs.coil.core)
      api(libs.kermit)
      api(libs.kotlin.result)
      api(libs.kotlinx.datetime)
    }
    iosMain.dependencies {
      api(libs.koin.core)
    }
  }
}
