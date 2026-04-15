import java.util.Properties

plugins {
  id("io.openbeta.androidLibrary")
  id("io.openbeta.kotlinMultiplatform")
  alias(libs.plugins.apollo)
  alias(libs.plugins.ksp)
  alias(libs.plugins.ktorfit)
  alias(libs.plugins.kotlin.serialization)
}

android {
  namespace = "io.openbeta.data.remote"
}

val generateBuildKonfig by tasks.registering {
  val outputDir = layout.buildDirectory.dir("generated/buildkonfig/commonMain/io/openbeta/data/remote")
  outputs.dir(outputDir)

  val propsFile = project.rootProject.file("local.properties")
  val props = Properties().apply { if (propsFile.exists()) load(propsFile.inputStream()) }
  val typeSenseApiKey = props.getProperty("TYPE_SENSE_API_KEY") ?: ""

  inputs.property("typeSenseApiKey", typeSenseApiKey)

  doLast {
    val tsKey = inputs.properties["typeSenseApiKey"] as String
    outputDir.get().asFile.apply {
      mkdirs()
      resolve("BuildKonfig.kt").writeText(
        """
        package io.openbeta.`data`.remote

        import kotlin.String

        internal object BuildKonfig {
          val TYPE_SENSE_API_KEY: String = "$tsKey"
        }
        """.trimIndent(),
      )
    }
  }
}

// TODO: Remove workaround once Foso/Ktorfit#1010 issue is resolved.
// Tracked by https://github.com/OpenBeta/openbeta-mobile/issues/845
ktorfit {
  compilerPluginVersion.set("2.3.3")
}

kotlin {
  sourceSets {
    commonMain {
      kotlin.srcDir(generateBuildKonfig.map { layout.buildDirectory.dir("generated/buildkonfig/commonMain") })
    }
    androidMain.dependencies {
      implementation(libs.ktor.client.cio)
      implementation(libs.koin.android)
    }
    commonMain.dependencies {
      api(project.dependencies.platform(libs.koin.bom))

      api(project(":util:common"))
      api(project(":util:network"))
      api(libs.koin.core)

      implementation(project(":data:auth"))
      implementation(project(":data:auth:local"))
      implementation(project(":data:auth:remote"))
      implementation(libs.apollo.api)
      implementation(libs.apollo.engine.ktor)
      implementation(libs.apollo.normalizedCache)
      implementation(libs.apollo.normalizedCacheSqlite)
      implementation(libs.apollo.runtime)
      implementation(libs.coil.network.ktor)
      implementation(libs.coil.core)
      implementation(libs.kermit)
      implementation(libs.kotlin.stdlib)
      implementation(libs.kotlinx.serialization)
      implementation(libs.ktor.client.auth)
      implementation(libs.ktor.client.contentNegotiation)
      implementation(libs.ktor.client.logging)
      implementation(libs.ktor.serialization)
      implementation(libs.ktorfit)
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
  }
}
