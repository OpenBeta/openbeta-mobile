plugins {
  alias(libs.plugins.openbeta.kmpLibrary)
}

kotlin {
  sourceSets {
    commonMain.dependencies {
      api(projects.util.common)

      api(libs.apollo.api)
      api(libs.ktor.client.core)
      api(libs.ktor.client.logging)
      api(libs.kermit)
      api(libs.koin.core)

      implementation(libs.kotlinx.io.core)
    }
    commonTest.dependencies {
      implementation(libs.kotlin.test)
      implementation(libs.okio)
    }
  }
}
