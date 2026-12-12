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
        api(libs.kotlinx.coroutines.core)
        api(libs.koin.core)

        implementation(project(":util:common"))
        implementation(project(":util:coroutines"))

        implementation(libs.compass.geolocation)
        implementation(libs.compass.geolocation.mobile)
        implementation(libs.kermit)
      }
    }
  }
}
