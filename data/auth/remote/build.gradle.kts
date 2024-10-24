import com.codingfeline.buildkonfig.compiler.FieldSpec.Type.STRING
import java.util.Properties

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

  defaultConfigs {
    val localPropertiesFile = project.rootProject.file("local.properties")
    val properties = Properties()
    properties.load(localPropertiesFile.inputStream())
    buildConfigField(
      type = STRING,
      name = "AUTH0_HOST",
      value = "https://dev-fmjy7n5n.us.auth0.com/",
    )
    buildConfigField(
      type = STRING,
      name = "AUTH0_CLIENT_ID",
      value = properties.getProperty("AUTH0_CLIENT_ID"),
    )
    buildConfigField(
      type = STRING,
      name = "AUTH0_CLIENT_SECRET",
      value = properties.getProperty("AUTH0_CLIENT_SECRET"),
    )
    buildConfigField(
      type = STRING,
      name = "AUTH0_AUDIENCE",
      value = "https://api.openbeta.io",
    )
  }
}

tasks.named("runKtlintCheckOverCommonMainSourceSet") {
  dependsOn("kspCommonMainKotlinMetadata")
}

tasks.named("runKtlintFormatOverCommonMainSourceSet") {
  dependsOn("kspCommonMainKotlinMetadata")
}
