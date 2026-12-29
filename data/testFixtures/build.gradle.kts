plugins {
  alias(libs.plugins.openbeta.kmpLibrary)
}

kotlin {
  sourceSets {
    commonMain.dependencies {
      api(projects.data.auth.local)
      api(projects.data.auth.remote)
      api(projects.data.local)
      api(projects.data.remote)
      api(projects.util.common)

      api(libs.androidx.datastore)
      api(libs.androidx.datastore.preferences)
      api(libs.kotlin.result)
      api(libs.kotlinx.coroutines.core)

      implementation(libs.apollo.api)
    }
  }
}
