plugins {
  alias(libs.plugins.openbeta.kmpLibrary)
  alias(libs.plugins.ksp)
  alias(libs.plugins.room)
}

kotlin {
  sourceSets {
    androidMain.dependencies {
      implementation(libs.koin.android)
    }
    commonMain.dependencies {
      api(projects.util.common)
      api(libs.koin.core)
      api(libs.kotlin.result)
      api(libs.kotlinx.coroutines.core)

      implementation(projects.util.coroutines)

      implementation(libs.androidx.datastore)
      implementation(libs.androidx.datastore.preferences)
      implementation(libs.androidx.room.runtime)
      implementation(libs.androidx.sqlite)
      implementation(libs.kermit)
      implementation(libs.okio)
    }
    commonTest.dependencies {
      implementation(projects.data.testFixtures)

      implementation(libs.kotlin.test)
      implementation(libs.kotlinx.coroutines.test)
      implementation(libs.turbine)
    }
  }
}

dependencies {
  add("kspAndroid", libs.androidx.room.compiler)
  add("kspIosSimulatorArm64", libs.androidx.room.compiler)
  add("kspIosArm64", libs.androidx.room.compiler)
}

room {
  schemaDirectory("$projectDir/schemas")
}
