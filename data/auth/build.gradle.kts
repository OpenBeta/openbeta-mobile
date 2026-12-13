plugins {
  alias(libs.plugins.openbeta.androidLibrary)
  alias(libs.plugins.openbeta.kotlinMultiplatform)
}

kotlin {
  sourceSets {
    commonMain.dependencies {
      api(libs.koin.core)

      implementation(projects.data.auth.local)
      implementation(projects.data.auth.remote)
    }
  }
}
