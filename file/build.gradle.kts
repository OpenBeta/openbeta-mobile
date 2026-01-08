plugins {
  id("io.openbeta.androidLibrary")
  id("io.openbeta.kotlinMultiplatform")
}

android {
  namespace = "io.openbeta.file"
}

kotlin {
  sourceSets {
    commonMain {
      dependencies {
        api(project.dependencies.platform(libs.koin.bom))

        api(project(":util:common"))

        api(libs.kotlin.stdlib)
        api(libs.kotlinx.coroutines.core)
        api(libs.koin.core)

        implementation(libs.filekit.core)
        implementation(libs.filekit.dialogs)
      }
    }
  }
}
