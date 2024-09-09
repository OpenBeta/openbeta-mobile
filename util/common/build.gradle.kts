plugins {
  id("io.openbeta.androidLibrary")
  id("io.openbeta.kotlinMultiplatform")
}

android {
  namespace = "io.openbeta.util.common"
}

kotlin {
  sourceSets {
    commonMain.dependencies {
      api(libs.kermit)
    }
  }
}
