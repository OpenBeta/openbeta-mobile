import io.openbeta.convention.registerBuildKonfig

plugins {
  alias(libs.plugins.openbeta.androidLibrary)
  alias(libs.plugins.openbeta.kotlinMultiplatform)
  alias(libs.plugins.compose)
  alias(libs.plugins.compose.compiler)
  alias(libs.plugins.kotlin.serialization)
}

registerBuildKonfig(
  packageName = "io.openbeta.features",
  fields = mapOf("MAP_TILER_KEY" to "MAP_TILER_KEY"),
)

dependencies {
  lintChecks(libs.compose.lint.checks)

  androidRuntimeClasspath(libs.compose.uiTooling)
}

kotlin {
  sourceSets {
    androidMain.dependencies {
      runtimeOnly(libs.maplibre.compose.runtimeVulkanAndroid)
    }
    commonMain.dependencies {
      api(project(":data"))
      api(project(":location"))
      api(project(":navigation"))

      implementation(project(":feature-flags"))
      implementation(project(":file"))
      implementation(project(":notification"))
      implementation(project(":ui-common"))
      implementation(project(":util:common"))

      api(project.dependencies.platform(libs.coil.bom))
      api(project.dependencies.platform(libs.koin.bom))

      api(libs.androidx.lifecycle.runtime.compose)
      api(libs.coil.compose)
      api(libs.coil.compose.core)
      api(libs.coil.network.ktor)
      api(libs.compose.components.resources)
      api(libs.compose.foundation)
      api(libs.compose.material3)
      api(libs.compose.runtime)
      api(libs.compose.ui)
      api(libs.koin.compose)
      api(libs.koin.core)
      api(libs.koin.viewmodel)
      api(libs.koalaplot.core)
      api(libs.mikepenz.markdown.renderer.m3)
      api(libs.kotlin.stdlib)
      api(libs.kotlinx.coroutines.core)
      api(libs.kotlinx.serialization)
      api(libs.maplibre.compose)
      api(libs.maplibre.compose.material3)
      api(libs.paging.compose)
      api(libs.zoomable)

      implementation(libs.androidx.compose.viewmodel)
      implementation(libs.androidx.navigation.compose)
      implementation(libs.compose.preview)
      implementation(libs.kermit)
      implementation(libs.kotlin.result)
      implementation(libs.kotlinx.datetime)
      implementation(libs.kotlinx.io.core)
    }
  }
}
