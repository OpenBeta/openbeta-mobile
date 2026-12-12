plugins {
  alias(libs.plugins.openbeta.androidLibrary)
  alias(libs.plugins.openbeta.kotlinMultiplatform)
  alias(libs.plugins.ksp)
  alias(libs.plugins.room)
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
      api(libs.kotlin.result)
      api(libs.kotlinx.coroutines.core)

      implementation(project(":util:coroutines"))

      implementation(libs.androidx.datastore)
      implementation(libs.androidx.datastore.preferences)
      implementation(libs.androidx.room.runtime)
      implementation(libs.androidx.sqlite)
      implementation(libs.kermit)
      implementation(libs.kotlin.stdlib)
      implementation(libs.okio)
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
