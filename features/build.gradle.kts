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
      implementation(compose.preview)
      implementation(compose.uiTooling)
      implementation(libs.maplibre)
      implementation(libs.maplibre.scalebar.get().toString()) {
        exclude(
          group = "org.maplibre.gl",
          module = "android-sdk",
        )
      }
    }
    commonMain.dependencies {
      api(project(":data"))
      api(project(":navigation"))
      api(project(":ui-common"))
      api(project(":util:common"))
      api(project(":util:markdown"))

      api(project.dependencies.platform(libs.coil.bom))
      api(project.dependencies.platform(libs.koin.bom))

      api(compose.runtime)
      api(libs.koin.compose)
      api(libs.koin.core)
      api(libs.koin.viewmodel)
      api(libs.kotlin.stdlib)
      api(libs.kotlinx.serialization)

      implementation(compose.components.resources)
      implementation(compose.material3)
      implementation(compose.materialIconsExtended)
      implementation(compose.ui)
      implementation(libs.androidx.lifecycle.runtime.compose)
      implementation(libs.coil.compose)
      implementation(libs.coil.compose.core)
      implementation(libs.coil.network.ktor)
      implementation(libs.koalaplot.core)
      implementation(libs.zoomable)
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
