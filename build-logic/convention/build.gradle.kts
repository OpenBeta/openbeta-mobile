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
    register("kotlinMultiplatform"){
      id = "io.openbeta.kotlinMultiplatform"
      implementationClass = "KotlinMultiplatformPlugin"
    }
  }
}