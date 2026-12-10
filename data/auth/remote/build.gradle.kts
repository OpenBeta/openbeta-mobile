import io.openbeta.convention.registerBuildKonfig

plugins {
  id("io.openbeta.androidLibrary")
  id("io.openbeta.kotlinMultiplatform")
  alias(libs.plugins.ksp)
  alias(libs.plugins.ktorfit)
  alias(libs.plugins.kotlin.serialization)
}

registerBuildKonfig(
  packageName = "io.openbeta.data.auth.remote",
  fields = mapOf("AUTH_SECRET" to "AUTH_PROD_SECRET"),
)

kotlin {

  compilerOptions {
    freeCompilerArgs.set(listOf("-module-name", "auth_remote"))
  }
  sourceSets {
    commonMain {
    }
    commonMain.dependencies {
      api(project.dependencies.platform(libs.koin.bom))

      api(project(":data:auth:local"))
      api(project(":util:common"))
      api(project(":util:coroutines"))
      api(project(":util:network"))
      api(libs.koin.core)

      implementation(libs.kotlinx.serialization)
      implementation(libs.ktor.client.auth)
      implementation(libs.ktor.client.logging)
      implementation(libs.ktor.client.contentNegotiation)
      implementation(libs.ktor.serialization)
      implementation(libs.ktorfit)
    }
    iosMain.dependencies {
      implementation(libs.ktor.client.darwin)
    }
  }
}
