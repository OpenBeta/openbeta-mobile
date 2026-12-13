plugins {
  alias(libs.plugins.openbeta.androidLibrary)
  alias(libs.plugins.openbeta.kotlinMultiplatform)
}

kotlin {
  sourceSets {
    commonMain.dependencies {
      api(libs.coil.core)
      api(libs.kermit)
      api(libs.kotlin.result)
      api(libs.kotlin.stdlib)
      api(libs.kotlinx.datetime)
    }
    iosMain.dependencies {
      api(libs.koin.core)
    }
  }
}
