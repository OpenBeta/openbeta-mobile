import com.codingfeline.buildkonfig.compiler.FieldSpec.Type.STRING
import java.util.Properties

buildscript {
  repositories {
    mavenCentral()
  }
  dependencies {
    classpath(libs.buildKonfig.gradlePlugin)
  }
}

plugins {
  id("io.openbeta.androidLibrary")
  id("io.openbeta.kotlinMultiplatform")
  alias(libs.plugins.buildKonfig)
  alias(libs.plugins.compose)
  alias(libs.plugins.compose.compiler)
  alias(libs.plugins.kotlin.serialization)
}

android {
  namespace = "io.openbeta.features"

  buildFeatures {
    compose = true
  }
}

kotlin {
  sourceSets {
    androidMain.dependencies {
      api(libs.compose.preview)
      api(libs.compose.uiTooling)
    }
    commonMain.dependencies {
      api(project(":data"))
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

buildkonfig {
  packageName = "io.openbeta.features"

  defaultConfigs {
    val localPropertiesFile = project.rootProject.file("local.properties")
    val properties = Properties()
    properties.load(localPropertiesFile.inputStream())

    buildConfigField(
      type = STRING,
      name = "MAP_TILER_KEY",
      value = properties.getProperty("MAP_TILER_KEY"),
    )
  }
}
