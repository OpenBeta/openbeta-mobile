plugins {
  alias(libs.plugins.openbeta.kmpLibrary)
}

kotlin {
  sourceSets {
    androidMain.dependencies {
      implementation(libs.androidx.work.runtime)
      implementation(libs.koin.android)
    }
    commonMain.dependencies {
      api(libs.koin.core)
      api(libs.kotlinx.coroutines.core)
    }
    commonTest.dependencies {
      implementation(libs.kotlin.test)
      implementation(libs.kotlinx.coroutines.test)
      implementation(libs.turbine)
    }
    iosMain.dependencies {
      implementation(projects.util.coroutines)
    }
  }
}
