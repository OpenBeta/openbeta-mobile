plugins {
  alias(libs.plugins.openbeta.kmpLibrary)
}

kotlin {
  sourceSets {
    commonMain {
      dependencies {
        api(libs.kotlinx.io.core)
        api(libs.koin.core)

        implementation(libs.filekit.core)
        implementation(libs.filekit.dialogs)
      }
    }
  }
}
