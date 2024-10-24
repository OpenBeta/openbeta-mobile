plugins {
  id("io.openbeta.androidLibrary")
  id("io.openbeta.kotlinMultiplatform")
}

android {
  namespace = "io.openbeta.data.auth.local"
}

kotlin {
  sourceSets {
    androidMain.dependencies {
      implementation(libs.koin.android)
    }
    commonMain.dependencies {
      api(project.dependencies.platform(libs.koin.bom))

      api(libs.koin.core)

      implementation(libs.kvault)
    }
  }
}
