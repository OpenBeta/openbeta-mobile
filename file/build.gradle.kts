plugins {
  id("io.openbeta.androidLibrary")
  id("io.openbeta.kotlinMultiplatform")
}

kotlin {

  sourceSets {
    commonMain {
      dependencies {
        api(project.dependencies.platform(libs.koin.bom))

        api(libs.kotlin.stdlib)
        api(libs.kotlinx.io.core)
        api(libs.koin.core)

        implementation(libs.filekit.core)
        implementation(libs.filekit.dialogs)
      }
    }
  }
}
