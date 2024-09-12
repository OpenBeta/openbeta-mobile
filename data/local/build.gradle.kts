plugins {
  id("io.openbeta.androidLibrary")
  id("io.openbeta.kotlinMultiplatform")
  alias(libs.plugins.ksp)
  alias(libs.plugins.room)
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
      api(project(":util:coroutines"))
      api(libs.koin.core)

      implementation(libs.androidx.datastore)
      implementation(libs.androidx.datastore.preferences)
      implementation(libs.androidx.room.runtime)
      implementation(libs.androidx.sqlite)
      implementation(libs.kermit)
      implementation(libs.kotlin.stdlib)
      implementation(libs.kotlinx.coroutines.core)
    }
  }
}

dependencies {
  add("kspAndroid", libs.androidx.room.compiler)
  add("kspIosSimulatorArm64", libs.androidx.room.compiler)
  add("kspIosX64", libs.androidx.room.compiler)
  add("kspIosArm64", libs.androidx.room.compiler)
}

room {
  schemaDirectory("$projectDir/schemas")
}
