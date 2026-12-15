plugins {
  alias(libs.plugins.openbeta.kmpLibrary)
  alias(libs.plugins.openbeta.compose)
}

kotlin {
  sourceSets {
    androidMain.dependencies {
      api(libs.koin.android)

      implementation(libs.androidx.annotation)
      implementation(libs.androidx.core.ktx)
    }
    commonMain.dependencies {
      api(projects.data)
      api(projects.util.common)

      api(libs.androidx.compose.runtime.retain)
      api(libs.compose.components.resources)
      api(libs.compose.foundation)
      api(libs.compose.material3)
      api(libs.compose.runtime)
      api(libs.compose.ui)
      api(libs.jetbrains.lifecycle.runtime.compose)
      api(libs.koin.compose)
      api(libs.koin.core)
      api(libs.kotlin.result)
      api(libs.kotlinx.coroutines.core)
      api(libs.moko.permissions)

      implementation(libs.kermit)
      implementation(libs.moko.permissions.location)
    }
  }
}
