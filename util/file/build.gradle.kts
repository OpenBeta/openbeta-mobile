plugins {
  id("io.openbeta.androidLibrary")
  id("io.openbeta.kotlinMultiplatform")
}

android {
  namespace = "io.openbeta.util.file"
}

kotlin {
  sourceSets {
    androidMain.dependencies {
      implementation(libs.koin.android)
    }
    commonMain.dependencies {
      api(project.dependencies.platform(libs.koin.bom))

      api(project(":util:common"))

      api(libs.koin.core)
      api(libs.kotlin.stdlib)
      api(libs.kotlinx.io.core)
    }
    iosMain.dependencies {
      api(project.dependencies.platform(libs.koin.bom))

      api(libs.koin.core)
    }
  }
}
