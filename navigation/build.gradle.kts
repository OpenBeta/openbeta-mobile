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
        api(project.dependencies.platform(libs.koin.bom))

        api(libs.androidx.navigation.compose)
        api(libs.compose.runtime)
        api(libs.compose.runtime.saveable)
        api(libs.koin.core)
        api(libs.kotlin.stdlib)
        api(libs.kotlinx.coroutines.core)

        implementation(project(":util:common"))

        implementation(libs.kermit)
      }
    }
  }
}
