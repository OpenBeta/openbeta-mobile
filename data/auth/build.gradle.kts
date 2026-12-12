plugins {
  alias(libs.plugins.openbeta.androidLibrary)
  alias(libs.plugins.openbeta.kotlinMultiplatform)
}

kotlin {
  sourceSets {
    commonMain.dependencies {
      api(project.dependencies.platform(libs.koin.bom))

      api(libs.koin.core)

      implementation(project(":data:auth:local"))
      implementation(project(":data:auth:remote"))
    }
  }
}
