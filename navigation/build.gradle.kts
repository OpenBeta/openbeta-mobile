plugins {
  alias(libs.plugins.openbeta.androidLibrary)
  alias(libs.plugins.openbeta.kotlinMultiplatform)
  alias(libs.plugins.compose)
  alias(libs.plugins.compose.compiler)
}

kotlin {
  sourceSets {
    commonMain {
      dependencies {
        api(libs.compose.runtime)
        api(libs.compose.runtime.saveable)
        api(libs.jetbrains.navigation.compose)
        api(libs.koin.core)
        api(libs.kotlinx.coroutines.core)

        implementation(projects.util.common)

        implementation(libs.kermit)
      }
    }
  }
}
