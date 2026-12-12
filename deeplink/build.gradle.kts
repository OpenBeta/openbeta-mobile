plugins {
  alias(libs.plugins.openbeta.androidLibrary)
  alias(libs.plugins.openbeta.kotlinMultiplatform)
}

kotlin {
  sourceSets {
    commonMain.dependencies {
      api(project.dependencies.platform(libs.koin.bom))

      api(libs.koin.core)

      api(project(":navigation"))

      implementation(project(":features"))
      implementation(project(":util:common"))

      implementation(libs.kermit)
    }
  }
}
