import io.openbeta.convention.registerBuildKonfig

plugins {
  alias(libs.plugins.openbeta.kmpLibrary)
  alias(libs.plugins.openbeta.compose)
  alias(libs.plugins.kotlin.serialization)
}

registerBuildKonfig(
  packageName = "io.openbeta.features",
  fields = mapOf("MAP_TILER_KEY" to "MAP_TILER_KEY"),
)

kotlin {
  sourceSets {
    androidMain.dependencies {
      runtimeOnly(libs.maplibre.compose.runtimeVulkanAndroid)
    }
    commonMain.dependencies {
      api(projects.data)
      api(projects.location)

      implementation(projects.featureFlags)
      implementation(projects.file)
      implementation(projects.navigation)
      implementation(projects.network)
      implementation(projects.notification)
      implementation(projects.uiCommon)
      implementation(projects.util.common)

      api(libs.androidx.compose.runtime.retain)
      api(libs.coil.compose)
      api(libs.coil.compose.core)
      api(libs.coil.network.ktor)
      api(libs.compose.components.resources)
      api(libs.compose.foundation)
      api(libs.compose.material3)
      api(libs.compose.runtime)
      api(libs.compose.ui)
      api(libs.jetbrains.lifecycle.runtime.compose)
      api(libs.jetbrains.navigation3.ui)
      api(libs.jetbrains.navigationevent.compose)
      api(libs.koin.compose)
      api(libs.koin.core)
      api(libs.koalaplot.core)
      api(libs.mikepenz.markdown.renderer.m3)
      api(libs.kotlinx.coroutines.core)
      api(libs.kotlinx.serialization)
      api(libs.maplibre.compose)
      api(libs.maplibre.compose.material3)
      api(libs.paging.compose)
      api(libs.zoomable)

      implementation(libs.kermit)
      implementation(libs.kotlin.result)
      implementation(libs.kotlinx.datetime)
      implementation(libs.kotlinx.io.core)
    }
    commonTest.dependencies {
      implementation(projects.features.testFixtures)

      implementation(libs.kotlin.test)
      implementation(libs.kotlinx.coroutines.test)
      implementation(libs.turbine)
    }
  }
}
