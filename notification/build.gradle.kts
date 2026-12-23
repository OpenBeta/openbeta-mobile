plugins {
  alias(libs.plugins.openbeta.kmpLibrary)
}

kotlin {
  sourceSets {
    commonMain {
      dependencies {
        api(libs.compose.components.resources)
        api(libs.kotlinx.coroutines.core)
        api(libs.koin.core)
      }
    }
    commonTest {
      dependencies {
        implementation(libs.kotlin.test)
        implementation(libs.kotlinx.coroutines.test)
        implementation(libs.turbine)
      }
    }
  }
}
