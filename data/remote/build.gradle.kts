import io.openbeta.convention.registerBuildKonfig

plugins {
  alias(libs.plugins.openbeta.kmpLibrary)
  alias(libs.plugins.apollo)
  alias(libs.plugins.ksp)
  alias(libs.plugins.ktorfit)
  alias(libs.plugins.kotlin.serialization)
}

registerBuildKonfig(
  packageName = "io.openbeta.data.remote",
  fields = mapOf(
    "TYPE_SENSE_API_KEY" to "TYPE_SENSE_API_KEY",
    "OPENBETA_API_URL" to "OPENBETA_API_URL",
  ),
  defaults = mapOf("OPENBETA_API_URL" to "https://api.openbeta.io/"),
)

kotlin {
  sourceSets {
    androidMain.dependencies {
      implementation(libs.ktor.client.cio)
      implementation(libs.koin.android)
    }
    commonMain.dependencies {
      api(projects.util.common)
      api(libs.apollo.api)
      api(libs.apollo.normalizedCache)
      api(libs.apollo.runtime)
      api(libs.koin.core)
      api(libs.kotlin.result)
      api(libs.kotlinx.coroutines.core)
      api(libs.kotlinx.serialization)
      api(libs.ktor.client.core)
      api(libs.ktor.serialization)

      implementation(projects.data.auth)
      implementation(projects.util.coroutines)
      implementation(projects.util.network)
      implementation(libs.apollo.engine.ktor)
      implementation(libs.apollo.normalizedCacheSqlite)
      implementation(libs.coil.network.ktor)
      implementation(libs.coil.core)
      implementation(libs.kermit)
      implementation(libs.ktor.client.auth)
      implementation(libs.ktor.client.contentNegotiation)
      implementation(libs.ktor.client.logging)
      implementation(libs.ktorfit)
      implementation(libs.okio)
      implementation(libs.maplibre.compose)
    }
    commonTest.dependencies {
      implementation(projects.data.testFixtures)

      implementation(libs.apollo.testingSupport)
      implementation(libs.kotlin.test)
      implementation(libs.kotlinx.coroutines.test)
      implementation(libs.kotlinx.io.core)
      implementation(libs.ktor.client.mock)
      implementation(libs.turbine)
    }
    iosMain.dependencies {
      implementation(libs.ktor.client.darwin)
    }
  }
}

apollo {
  service("open_beta") {
    packageName.set("io.openbeta.data.remote")
    addTypename.set("always")
    introspection {
      endpointUrl.set("https://api.openbeta.io/graphql")
      schemaFile.set(file("src/commonMain/graphql/schema.graphqls"))
    }
    plugin(libs.apollo.normalizedCacheCompilerPlugin)
    pluginArgument("com.apollographql.cache.packageName", packageName.get())
  }
}
