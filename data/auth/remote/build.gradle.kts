import com.codingfeline.buildkonfig.compiler.FieldSpec.Type.STRING

plugins {
  id("io.openbeta.androidLibrary")
  id("io.openbeta.kotlinMultiplatform")
  alias(libs.plugins.buildKonfig)
  alias(libs.plugins.ksp)
  alias(libs.plugins.ktorfit)
  alias(libs.plugins.kotlin.serialization)
}

android {
  namespace = "io.openbeta.data.auth.remote"
}

kotlin {
  compilerOptions {
    freeCompilerArgs.set(listOf("-module-name", "auth_remote"))
  }
  sourceSets {
    commonMain.dependencies {
      api(project.dependencies.platform(libs.koin.bom))

      api(project(":data:auth:local"))
      api(project(":util:common"))
      api(project(":util:coroutines"))
      api(project(":util:network"))
      api(libs.koin.core)

      implementation(libs.kotlinx.serialization)
      implementation(libs.ktor.client.auth)
      implementation(libs.ktor.client.logging)
      implementation(libs.ktor.client.contentNegotiation)
      implementation(libs.ktor.serialization)
      implementation(libs.ktorfit)
    }
    iosMain.dependencies {
      implementation(libs.ktor.client.darwin)
    }
  }
}

buildkonfig {
  packageName = "io.openbeta.data.auth.remote"
  defaultConfigs { }

  defaultConfigs("stage") {
    buildConfigField(
      type = STRING,
      name = "AUTH_HOST",
      value = "https://stg.openbeta.io/",
    )
  }
  defaultConfigs("prod") {
    buildConfigField(
      type = STRING,
      name = "AUTH_HOST",
      value = "https://openbeta.io/",
    )
  }
}

tasks.named("runKtlintCheckOverCommonMainSourceSet") {
  dependsOn("kspCommonMainKotlinMetadata")
}

tasks.named("runKtlintFormatOverCommonMainSourceSet") {
  dependsOn("kspCommonMainKotlinMetadata")
}
