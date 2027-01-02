plugins {
  alias(libs.plugins.openbeta.kmpLibrary)
}

kotlin {
  sourceSets {
    commonMain {
      dependencies {
        api(libs.kotlinx.io.core)
        api(libs.koin.core)

        implementation(projects.util.coroutines)
        implementation(libs.filekit.core)
        implementation(libs.filekit.dialogs)
        implementation(libs.kotlinx.coroutines.core)
      }
    }
  }
}
