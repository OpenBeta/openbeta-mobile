import org.jetbrains.kotlin.gradle.plugin.mpp.Framework
import org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTarget

plugins {
  id("io.openbeta.androidLibrary")
  id("io.openbeta.kotlinMultiplatform")
  alias(libs.plugins.compose)
  alias(libs.plugins.compose.compiler)
}

kotlin {
  sourceSets {
    targets.withType<KotlinNativeTarget>().configureEach {
      binaries.withType<Framework> {
        baseName = "OpenBeta"

        isStatic = !debuggable

        export(project(":ui-common"))
      }
    }
    val commonMain by getting {
      dependencies {
        api(project(":ui-common"))
      }
    }
  }
}

android {
  namespace = "io.openbeta.shared"

  buildFeatures {
    compose = true
  }
}
