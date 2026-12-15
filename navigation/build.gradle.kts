plugins {
  alias(libs.plugins.openbeta.kmpLibrary)
  alias(libs.plugins.openbeta.compose)
}

kotlin {
  sourceSets {
    commonMain {
      dependencies {
        api(libs.androidx.compose.runtime.retain)
        api(libs.compose.runtime)
        api(libs.compose.runtime.saveable)
        api(libs.jetbrains.navigation3.ui)
        api(libs.koin.core)
        api(libs.kotlinx.coroutines.core)
        api(libs.kotlinx.serialization)

        implementation(projects.util.common)

        implementation(libs.compose.foundation)
        implementation(libs.compose.material3)
        implementation(libs.jetbrains.lifecycle.runtime.compose)
        implementation(libs.kermit)
      }
    }
  }
}
