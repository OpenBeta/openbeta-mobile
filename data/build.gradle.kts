plugins {
  id("io.openbeta.androidLibrary")
  id("io.openbeta.kotlinMultiplatform")
  alias(libs.plugins.compose)
  alias(libs.plugins.compose.compiler)
  alias(libs.plugins.kotlin.serialization)
  alias(libs.plugins.ksp)
  alias(libs.plugins.ktorfit)
}

android {
  namespace = "io.openbeta.data"

  buildFeatures {
    compose = true
  }
}

kotlin {
  sourceSets {
    commonMain.dependencies {
      api(project.dependencies.platform(libs.koin.bom))

      api(libs.koin.core)
      api(libs.kotlinx.collections.immutable)
      api(libs.kotlinx.coroutines.core)
      api(libs.kotlinx.datetime)
      api(libs.kotlinx.serialization)
      api(libs.paging.common)
      api(compose.runtime)

      implementation(project(":data:local"))
      implementation(project(":data:remote"))
      implementation(project(":data:auth:local"))
      implementation(project(":data:auth:remote"))
      implementation(project(":notification"))
      implementation(project(":util:coroutines"))
      implementation(libs.apollo.api)
      implementation(compose.components.resources)
    }
  }
}

tasks.named("runKtlintCheckOverCommonMainSourceSet") {
  dependsOn("kspCommonMainKotlinMetadata")
}

tasks.named("runKtlintFormatOverCommonMainSourceSet") {
  dependsOn("kspCommonMainKotlinMetadata")
}
