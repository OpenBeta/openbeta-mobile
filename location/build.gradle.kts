plugins {
  alias(libs.plugins.openbeta.androidLibrary)
  alias(libs.plugins.openbeta.kotlinMultiplatform)
}

kotlin {
  sourceSets {
    commonMain {
      dependencies {
        api(project.dependencies.platform(libs.koin.bom))

        api(libs.kotlin.stdlib)
        api(libs.kotlinx.coroutines.core)
        api(libs.koin.core)

        implementation(projects.util.common)
        implementation(projects.util.coroutines)

        implementation(libs.compass.geolocation)
        implementation(libs.compass.geolocation.mobile)
        implementation(libs.kermit)
      }
    }
  }
}
