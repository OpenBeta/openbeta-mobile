plugins {
  alias(libs.plugins.openbeta.kmpLibrary)
  alias(libs.plugins.openbeta.compose)
  alias(libs.plugins.kotlin.serialization)
  alias(libs.plugins.ksp)
  alias(libs.plugins.ktorfit)
}

kotlin {
  sourceSets {
    commonMain.dependencies {
      api(projects.featureFlags)
      api(projects.util.common)

      api(libs.compose.components.resources)
      api(libs.compose.runtime)
      api(libs.koin.core)
      api(libs.kotlin.result)
      api(libs.kotlinx.coroutines.core)
      api(libs.kotlinx.datetime)
      api(libs.kotlinx.io.core)
      api(libs.kotlinx.serialization)
      api(libs.paging.common)

      implementation(projects.data.auth.local)
      implementation(projects.data.auth.remote)
      implementation(projects.data.local)
      implementation(projects.data.remote)
      implementation(projects.network)
      implementation(projects.util.coroutines)
      implementation(libs.apollo.api)
      implementation(libs.kermit)
      implementation(libs.ktor.client.core)
      implementation(libs.okio)
    }
    commonTest.dependencies {
      implementation(projects.data.testFixtures)

      implementation(libs.kotlin.test)
      implementation(libs.kotlinx.coroutines.test)
      implementation(libs.paging.testing)
      implementation(libs.turbine)
    }
  }
}
