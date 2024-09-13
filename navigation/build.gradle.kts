plugins {
  id("io.openbeta.androidLibrary")
  id("io.openbeta.kotlinMultiplatform")
}

android {
  namespace = "io.openbeta.navigation"
}

kotlin {
  sourceSets {
    commonMain {
      dependencies {
        api(project.dependencies.platform(libs.koin.bom))

        api(project(":util:common"))

        api(libs.kotlin.stdlib)
        api(libs.kotlinx.coroutines.core)
        api(libs.koin.core)
        api(libs.voyager.navigator)
      }
    }
  }
}
