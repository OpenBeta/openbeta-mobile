plugins {
  `kotlin-dsl`
  alias(libs.plugins.ktlint)
}

group = "io.openbeta.buildlogic"

dependencies {
  compileOnly(libs.android.gradlePlugin)
  compileOnly(libs.compose.gradlePlugin)
  compileOnly(libs.dependencyAnalysis.gradlePlugin)
  compileOnly(libs.detekt.gradlePlugin)
  compileOnly(libs.kotlin.gradlePlugin)
  compileOnly(libs.ktlint.gradlePlugin)
}

ktlint {
  debug = true
  android = false

  filter {
    exclude { element ->
      element.file.path.contains("generated")
    }
  }
}

gradlePlugin {
  plugins {
    register("root") {
      id = "io.openbeta.root"
      implementationClass = "io.openbeta.convention.plugin.RootPlugin"
    }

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

    register("androidTest") {
      id = "io.openbeta.androidTest"
      implementationClass = "io.openbeta.convention.plugin.AndroidTestPlugin"
    }
  }
}
