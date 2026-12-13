plugins {
  alias(libs.plugins.openbeta.androidLibrary)
  alias(libs.plugins.openbeta.kotlinMultiplatform)
}

kotlin {
  sourceSets {
    commonMain.dependencies {
      api(libs.koin.core)

      api(projects.navigation)

      implementation(projects.features)
      implementation(projects.util.common)

      implementation(libs.kermit)
    }
  }
}
