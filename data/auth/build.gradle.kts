plugins {
  alias(libs.plugins.openbeta.kmpLibrary)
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
