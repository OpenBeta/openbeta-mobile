import org.jetbrains.kotlin.gradle.plugin.mpp.Framework
import org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTarget

plugins {
  id("io.openbeta.androidLibrary")
  id("io.openbeta.kotlinMultiplatform")
  alias(libs.plugins.compose)
  alias(libs.plugins.compose.compiler)
}

kotlin {
  targets.withType<KotlinNativeTarget>().configureEach {
    binaries.withType<Framework> {
      baseName = "OpenBeta"

      isStatic = !debuggable

      export(project(":ui-common"))
    }
  }
  sourceSets {
    commonMain.dependencies {
      api(project(":navigation"))
      api(project(":ui-common"))

      api(project.dependencies.platform(libs.koin.bom))

      api(compose.runtime)
      api(libs.koin.compose)
      api(libs.koin.core)
      api(libs.kotlin.stdlib)
      api(libs.voyager.navigator)

      implementation(compose.material3)
      implementation(compose.ui)
    }
  }
}

android {
  namespace = "io.openbeta.common"

  buildFeatures {
    compose = true
  }
}
