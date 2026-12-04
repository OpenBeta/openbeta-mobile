plugins {
  id("io.openbeta.androidLibrary")
  id("io.openbeta.kotlinMultiplatform")
}

kotlin {

  sourceSets {
    commonMain.dependencies {
      api(project.dependencies.platform(libs.koin.bom))

      api(project(":util:common"))

      api(libs.apollo.api)
      api(libs.ktor.client.core)
      api(libs.ktor.client.logging)
      api(libs.koin.core)
    }
  }
}
