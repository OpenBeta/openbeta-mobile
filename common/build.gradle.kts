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
