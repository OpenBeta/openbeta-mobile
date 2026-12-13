plugins {
  alias(libs.plugins.openbeta.androidLibrary)
  alias(libs.plugins.openbeta.kotlinMultiplatform)
  alias(libs.plugins.compose)
  alias(libs.plugins.compose.compiler)
  alias(libs.plugins.kotlin.serialization)
  alias(libs.plugins.ksp)
  alias(libs.plugins.ktorfit)
}

kotlin {
  sourceSets {
    commonMain.dependencies {
      api(project.dependencies.platform(libs.koin.bom))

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
      implementation(projects.notification)
      implementation(projects.util.coroutines)
      implementation(libs.apollo.api)
      implementation(libs.kermit)
      implementation(libs.ktor.client.core)
      implementation(libs.okio)
    }
  }
}
