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

      export(project(":data"))
      export(project(":features"))
      export(project(":navigation"))
      export(project(":ui-common"))
      export(project(":util:coroutines"))
    }
  }
  sourceSets {
    commonMain.dependencies {
      api(project(":data"))
      api(project(":features"))
      api(project(":navigation"))
      api(project(":ui-common"))
      api(project(":util:coroutines"))

      api(project.dependencies.platform(libs.koin.bom))

      api(compose.runtime)
      api(libs.androidx.navigation.compose)
      api(libs.koin.compose)
      api(libs.koin.core)
      api(libs.kotlin.stdlib)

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
