plugins {
  alias(libs.plugins.openbeta.kmpLibrary)
}

kotlin {
  sourceSets {
    commonMain.dependencies {
      api(projects.data.remote)

      api(libs.androidx.datastore)
      api(libs.androidx.datastore.preferences)
      api(libs.kotlinx.coroutines.core)
    }
  }
}
