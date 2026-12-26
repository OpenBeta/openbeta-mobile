plugins {
  alias(libs.plugins.openbeta.kmpLibrary)
  alias(libs.plugins.openbeta.compose)
}

kotlin {
  sourceSets {
    commonMain.dependencies {
      api(projects.data)
      api(projects.featureFlags)
      api(projects.file)
      api(projects.location)
      api(projects.network)
      api(projects.uiCommon)
      api(projects.util.common)

      api(libs.compose.components.resources)
      api(libs.kotlin.result)
      api(libs.kotlinx.coroutines.core)
      api(libs.kotlinx.io.core)
      api(libs.paging.common)
      api(libs.turbine)

      implementation(libs.compose.runtime)
      implementation(libs.jetbrains.lifecycle.runtime.compose)
      implementation(libs.kotlinx.datetime)
      implementation(libs.molecule.runtime)
    }
  }
}
