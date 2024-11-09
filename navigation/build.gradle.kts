plugins {
  id("io.openbeta.androidLibrary")
  id("io.openbeta.kotlinMultiplatform")
  alias(libs.plugins.compose)
  alias(libs.plugins.compose.compiler)
}

android {
  namespace = "io.openbeta.navigation"

  buildFeatures {
    compose = true
  }
}

kotlin {
  sourceSets {
    commonMain {
      dependencies {
        api(project.dependencies.platform(libs.koin.bom))

        api(project(":util:common"))

        api(compose.runtime)
        api(compose.runtimeSaveable)

        api(libs.androidx.compose.viewmodel)
        api(libs.androidx.material.navigation)
        api(libs.androidx.navigation.compose)
        api(libs.kotlin.stdlib)
        api(libs.kotlinx.coroutines.core)
        api(libs.koin.core)
      }
    }
  }
}
