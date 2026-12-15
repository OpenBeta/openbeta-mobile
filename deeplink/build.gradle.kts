plugins {
  alias(libs.plugins.openbeta.kmpLibrary)
}

kotlin {
  sourceSets {
    commonMain.dependencies {
      api(libs.koin.core)

      api(projects.navigation)

      implementation(projects.features)
      implementation(projects.util.common)

      implementation(libs.jetbrains.navigation3.ui)
      implementation(libs.kermit)
    }
  }
}
