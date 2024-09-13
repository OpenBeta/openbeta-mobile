plugins {
  id("io.openbeta.androidLibrary")
  id("io.openbeta.kotlinMultiplatform")
  alias(libs.plugins.compose)
  alias(libs.plugins.compose.compiler)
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
      api(libs.kotlin.stdlib)
      api(libs.voyager.navigator)

      implementation(compose.components.resources)
      implementation(compose.material3)
      implementation(compose.materialIconsExtended)
      implementation(compose.ui)
      implementation(libs.androidx.compose.constraintLayout)
      implementation(libs.androidx.lifecycle.runtime.compose)
      implementation(libs.coil.compose)
      implementation(libs.coil.compose.core)
      implementation(libs.coil.network.ktor)
      implementation(libs.vico.core)
      implementation(libs.vico.compose)
      implementation(libs.voyager.koin)
      implementation(libs.voyager.screenModel)
    }
  }
}
