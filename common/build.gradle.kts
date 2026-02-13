import org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTarget
import java.net.URI

private val spmPackageName = "spmOpenBeta"

plugins {
  id("io.openbeta.androidLibrary")
  id("io.openbeta.kotlinMultiplatform")
  alias(libs.plugins.compose)
  alias(libs.plugins.compose.compiler)
  alias(libs.plugins.spm)
}

kotlin {
  listOf(
    iosArm64(),
    iosSimulatorArm64(),
  ).forEach {
    it.compilations {
      val main by getting {
        cinterops.create(spmPackageName)
      }
    }
  }
  targets.withType<KotlinNativeTarget>().configureEach {
    binaries.framework {
      baseName = "Common"
      freeCompilerArgs += listOf("-Xbinary=bundleId=io.openbeta.common")

      isStatic = !debuggable

      export(project(":data"))
      export(project(":data:auth"))
      export(project(":data:auth:local"))
      export(project(":data:auth:remote"))
      export(project(":data:local"))
      export(project(":data:remote"))
      export(project(":deeplink"))
      export(project(":features"))
      export(project(":file"))
      export(project(":location"))
      export(project(":navigation"))
      export(project(":notification"))
      export(project(":ui-common"))
      export(project(":util"))
      export(project(":util:common"))
      export(project(":util:coroutines"))
      export(project(":util:markdown"))
      export(project(":util:network"))
    }
  }
  sourceSets {
    commonMain.dependencies {
      api(project(":data"))
      api(project(":deeplink"))
      api(project(":features"))
      api(project(":navigation"))
      api(project(":network"))
      api(project(":notification"))
      api(project(":ui-common"))
      api(project(":util:coroutines"))

      api(project.dependencies.platform(libs.koin.bom))

      api(libs.androidx.material.navigation)
      api(libs.androidx.material.navigation)
      api(libs.androidx.navigation.compose)
      api(libs.compose.runtime)
      api(libs.kermit.crashlytics)
      api(libs.koin.compose)
      api(libs.koin.core)
      api(libs.kotlin.stdlib)

      implementation(libs.compose.components.resources)
      implementation(libs.compose.material3)
      implementation(libs.compose.ui)
    }
  }
}

android {
  namespace = "io.openbeta.common"

  buildFeatures {
    compose = true
  }
}

swiftPackageConfig {
  create(spmPackageName) {
    dependency {
      remotePackageVersion(
        url = URI("https://github.com/maplibre/maplibre-gl-native-distribution.git"),
        products = {
          add(
            names = arrayOf("MapLibre"),
            exportToKotlin = true,
          )
        },
        packageName = "maplibre-gl-native-distribution",
        version = "6.17.1",
      )
    }
  }
}
