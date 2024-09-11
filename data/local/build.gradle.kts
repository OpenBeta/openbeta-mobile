plugins {
  id("io.openbeta.androidLibrary")
  id("io.openbeta.kotlinMultiplatform")
}

android {
  namespace = "io.openbeta.data.local"
}

kotlin {
  sourceSets {
    androidMain.dependencies {
      implementation(libs.koin.android)
    }
    commonMain.dependencies {
      api(project.dependencies.platform(libs.koin.bom))

      api(project(":util:common"))
      api(libs.koin.core)

      implementation(libs.androidx.datastore)
      implementation(libs.androidx.datastore.preferences)
      implementation(libs.kermit)
      implementation(libs.kotlin.stdlib)
      implementation(libs.kotlinx.coroutines.core)
    }
  }
}
