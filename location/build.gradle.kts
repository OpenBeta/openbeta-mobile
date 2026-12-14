plugins {
  alias(libs.plugins.openbeta.kmpLibrary)
}

kotlin {
  sourceSets {
    commonMain {
      dependencies {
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
