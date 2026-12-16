plugins {
  alias(libs.plugins.openbeta.kmpLibrary)
}

kotlin {
  sourceSets {
    commonMain.dependencies {
      api(libs.jetbrains.navigation3.ui)
      api(libs.koin.core)
      api(libs.kotlinx.coroutines.core)

      implementation(projects.features)
      implementation(projects.util.common)

      implementation(libs.kermit)
    }
    commonTest.dependencies {
      implementation(libs.kotlin.test)
      implementation(libs.kotlinx.coroutines.test)
      implementation(libs.turbine)
    }
  }
}
