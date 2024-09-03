plugins {
  id("io.openbeta.androidLibrary")
  id("io.openbeta.kotlinMultiplatform")
}

android {
  namespace = "io.openbeta.ui.common"
}

kotlin {
  sourceSets {
    commonMain {
      dependencies {
        api(project.dependencies.platform(libs.koin.bom))

        api(libs.kotlin.stdlib)
        api(libs.koin.core)
        api(libs.voyager.navigator)
      }
    }
  }
}
