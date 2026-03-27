import java.util.Properties

plugins {
  id("io.openbeta.androidLibrary")
  id("io.openbeta.kotlinMultiplatform")
  alias(libs.plugins.ksp)
  alias(libs.plugins.ktorfit)
  alias(libs.plugins.kotlin.serialization)
}

android {
  namespace = "io.openbeta.data.auth.remote"
}

val generateBuildKonfig by tasks.registering {
  val outputDir = layout.buildDirectory.dir("generated/buildkonfig/commonMain/io/openbeta/data/auth/remote")
  outputs.dir(outputDir)

  val propsFile = project.rootProject.file("local.properties")
  val props = Properties().apply { if (propsFile.exists()) load(propsFile.inputStream()) }
  val authSecret = props.getProperty("AUTH_PROD_SECRET") ?: ""

  inputs.property("authSecret", authSecret)

  doLast {
    val secret = inputs.properties["authSecret"] as String
    outputDir.get().asFile.apply {
      mkdirs()
      resolve("BuildKonfig.kt").writeText(
        """
        package io.openbeta.`data`.auth.remote

        import kotlin.String

        internal object BuildKonfig {
          val AUTH_SECRET: String = "$secret"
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
  compilerOptions {
    freeCompilerArgs.set(listOf("-module-name", "auth_remote"))
  }
  sourceSets {
    commonMain {
      kotlin.srcDir(generateBuildKonfig.map { layout.buildDirectory.dir("generated/buildkonfig/commonMain") })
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
