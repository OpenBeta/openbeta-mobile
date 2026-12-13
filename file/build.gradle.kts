plugins {
  alias(libs.plugins.openbeta.androidLibrary)
  alias(libs.plugins.openbeta.kotlinMultiplatform)
}

kotlin {
  sourceSets {
    commonMain {
      dependencies {
        api(libs.kotlin.stdlib)
        api(libs.kotlinx.io.core)
        api(libs.koin.core)

        implementation(libs.filekit.core)
        implementation(libs.filekit.dialogs)
      }
    }
  }
}
