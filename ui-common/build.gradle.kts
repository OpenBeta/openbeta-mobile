plugins {
  id("io.openbeta.androidLibrary")
  id("io.openbeta.kotlinMultiplatform")
  alias(libs.plugins.compose)
  alias(libs.plugins.compose.compiler)
}

dependencies {
  lintChecks(libs.compose.lint.checks)
}

kotlin {

  sourceSets {
    androidMain.dependencies {
      api(project.dependencies.platform(libs.koin.bom))

      api(libs.koin.android)

      implementation(libs.androidx.annotation)
      implementation(libs.androidx.core.ktx)
    }
    commonMain.dependencies {
      api(project.dependencies.platform(libs.koin.bom))

      api(project(":data"))
      api(project(":util:common"))

      api(libs.compose.components.resources)
      api(libs.compose.foundation)
      api(libs.compose.material3)
      api(libs.compose.runtime)
      api(libs.compose.ui)
      api(libs.koin.compose)
      api(libs.koin.core)
      api(libs.kotlin.result)
      api(libs.kotlin.stdlib)
      api(libs.kotlinx.coroutines.core)
      api(libs.moko.permissions)

      implementation(libs.kermit)
      implementation(libs.moko.permissions.location)
    }
  }
}
