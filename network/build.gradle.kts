plugins {
  alias(libs.plugins.openbeta.kmpLibrary)
}

kotlin {
  sourceSets {
    commonMain {
      dependencies {
        api(libs.kotlinx.coroutines.core)
        api(libs.koin.core)

        implementation(projects.util.common)
        implementation(projects.util.coroutines)

        implementation(libs.apollo.runtime)
        implementation(libs.kermit)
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
