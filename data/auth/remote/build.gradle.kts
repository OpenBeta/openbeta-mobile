import io.openbeta.convention.registerBuildKonfig

plugins {
  alias(libs.plugins.openbeta.kmpLibrary)
  alias(libs.plugins.ksp)
  alias(libs.plugins.ktorfit)
  alias(libs.plugins.kotlin.serialization)
}

registerBuildKonfig(
  packageName = "io.openbeta.data.auth.remote",
  fields = mapOf("AUTH_SECRET" to "AUTH_PROD_SECRET"),
)

kotlin {
  sourceSets {
    commonMain.dependencies {
      api(projects.util.common)
      api(libs.koin.core)
      api(libs.kotlin.result)

      implementation(projects.data.auth.local)
      implementation(projects.util.coroutines)
      implementation(projects.util.network)

      implementation(libs.kermit)
      implementation(libs.kotlinx.coroutines.core)
      implementation(libs.kotlinx.serialization)
      implementation(libs.ktor.client.core)
      implementation(libs.ktor.client.auth)
      implementation(libs.ktor.client.logging)
      implementation(libs.ktor.client.contentNegotiation)
      implementation(libs.ktor.serialization)
      implementation(libs.ktorfit)
    }
    commonTest.dependencies {
      implementation(projects.data.testFixtures)

      implementation(libs.kotlin.test)
      implementation(libs.kotlinx.coroutines.test)
      implementation(libs.kotlinx.io.core)
    }
    iosMain.dependencies {
      implementation(libs.ktor.client.darwin)
    }
  }
}
