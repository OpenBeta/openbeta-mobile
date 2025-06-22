plugins {
  id("io.openbeta.androidLibrary")
  id("io.openbeta.kotlinMultiplatform")
}

android {
  namespace = "io.openbeta.deeplink"
}

kotlin {
  sourceSets {
    commonMain.dependencies {
      api(project.dependencies.platform(libs.koin.bom))

      api(libs.koin.core)
      api(libs.kotlinx.coroutines.core)

      api(project(":navigation"))
      api(project(":features"))
    }
  }
}
