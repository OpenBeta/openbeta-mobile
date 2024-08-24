plugins {
  `kotlin-dsl`
}

group = "io.openbeta.buildlogic"

dependencies {
  compileOnly(libs.android.gradlePlugin)
  compileOnly(libs.kotlin.gradlePlugin)
  compileOnly(libs.compose.gradlePlugin)
}

gradlePlugin {
  plugins {
    register("kotlinMultiplatform") {
      id = "io.openbeta.kotlinMultiplatform"
      implementationClass = "io.openbeta.convention.plugin.KotlinMultiplatformPlugin"
    }

    register("androidApplication") {
      id = "io.openbeta.androidApplication"
      implementationClass = "io.openbeta.convention.plugin.AndroidApplicationPlugin"
    }

    register("androidLibrary") {
      id = "io.openbeta.androidLibrary"
      implementationClass = "io.openbeta.convention.plugin.AndroidLibraryPlugin"
    }
  }
}