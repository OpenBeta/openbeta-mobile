import java.util.Properties

plugins {
  id("io.openbeta.androidLibrary")
  id("io.openbeta.kotlinMultiplatform")
  alias(libs.plugins.compose)
  alias(libs.plugins.compose.compiler)
  alias(libs.plugins.kotlin.serialization)
}

val generateBuildKonfig by tasks.registering {
  val outputDir = layout.buildDirectory.dir("generated/buildkonfig/commonMain/io/openbeta/features")
  outputs.dir(outputDir)

  val propsFile = project.rootProject.file("local.properties")
  val props = Properties().apply { if (propsFile.exists()) load(propsFile.inputStream()) }
  val mapTilerKey = props.getProperty("MAP_TILER_KEY") ?: ""

  inputs.property("mapTilerKey", mapTilerKey)

  doLast {
    val key = inputs.properties["mapTilerKey"] as String
    outputDir.get().asFile.apply {
      mkdirs()
      resolve("BuildKonfig.kt").writeText(
        """
        package io.openbeta.features

        import kotlin.String

        internal object BuildKonfig {
          val MAP_TILER_KEY: String = "$key"
        }
        """.trimIndent(),
      )
    }
  }
}

kotlin {

  sourceSets {
    commonMain {
      kotlin.srcDir(generateBuildKonfig.map { layout.buildDirectory.dir("generated/buildkonfig/commonMain") })
    }
    androidMain.dependencies {
      api(libs.compose.preview)
      api(libs.compose.uiTooling)

      runtimeOnly(
        "org.maplibre.compose:maplibre-compose-runtime-vulkan-android:0.21.0",
      )
    }
    commonMain.dependencies {
      api(project(":data"))
      api(project(":feature-flags"))
      api(project(":file"))
      api(project(":location"))
      api(project(":navigation"))
      api(project(":notification"))
      api(project(":ui-common"))
      api(project(":util:common"))

      api(project.dependencies.platform(libs.coil.bom))
      api(project.dependencies.platform(libs.koin.bom))

      api(libs.androidx.lifecycle.runtime.compose)
      api(libs.coil.compose)
      api(libs.coil.compose.core)
      api(libs.coil.network.ktor)
      api(libs.compose.components.resources)
      api(libs.compose.material3)
      api(libs.compose.runtime)
      api(libs.compose.ui)
      api(libs.koin.compose)
      api(libs.koin.core)
      api(libs.koin.viewmodel)
      api(libs.koalaplot.core)
      api(libs.mikepenz.markdown.renderer.m3)
      api(libs.kotlin.stdlib)
      api(libs.kotlinx.serialization)
      api(libs.maplibre.compose)
      api(libs.maplibre.compose.material3)
      api(libs.paging.compose)
      api(libs.zoomable)
    }
  }
}
