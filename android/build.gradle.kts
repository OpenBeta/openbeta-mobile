plugins {
  id("io.openbeta.androidApplication")
  alias(libs.plugins.compose)
  alias(libs.plugins.compose.compiler)
}

android {
  namespace = "io.openbeta"

  defaultConfig {
    applicationId = "io.openbeta"
    versionCode = 1
    versionName = "1.0"
  }
  buildFeatures {
    compose = true
  }
}

dependencies {
  debugImplementation(compose.uiTooling)
  implementation(project(":common"))

  implementation(compose.preview)
  implementation(libs.androidx.activity.compose)

  implementation(compose.runtime)
  implementation(compose.foundation)
  implementation(compose.material)
  implementation(compose.ui)
  implementation(compose.components.resources)
  implementation(compose.components.uiToolingPreview)
  implementation(compose.components.uiToolingPreview)
  implementation(libs.androidx.lifecycle.viewmodel)
  implementation(libs.androidx.lifecycle.runtime.compose)
}

