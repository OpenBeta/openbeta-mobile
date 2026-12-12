plugins {
  alias(libs.plugins.openbeta.androidLibrary)
  alias(libs.plugins.openbeta.kotlinMultiplatform)
}

kotlin {
  sourceSets {
    commonMain.dependencies {
      api(project.dependencies.platform(libs.coil.bom))

      api(libs.coil.core)
      api(libs.kermit)
      api(libs.kotlin.result)
      api(libs.kotlin.stdlib)
      api(libs.kotlinx.datetime)
    }
    iosMain.dependencies {
      api(project.dependencies.platform(libs.koin.bom))

      api(libs.koin.core)
    }
  }
}
