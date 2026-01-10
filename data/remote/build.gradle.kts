import com.codingfeline.buildkonfig.compiler.FieldSpec.Type.STRING
import java.util.Properties

buildscript {
  repositories {
    mavenCentral()
  }
  dependencies {
    classpath(libs.buildKonfig.gradlePlugin)
  }
}

plugins {
  id("io.openbeta.androidLibrary")
  id("io.openbeta.kotlinMultiplatform")
  alias(libs.plugins.apollo)
  alias(libs.plugins.buildKonfig)
  alias(libs.plugins.ksp)
  alias(libs.plugins.ktorfit)
  alias(libs.plugins.kotlin.serialization)
}

android {
  namespace = "io.openbeta.data.remote"
}

kotlin {
  sourceSets {
    androidMain.dependencies {
      implementation(libs.ktor.client.cio)
      implementation(libs.koin.android)
    }
    commonMain.dependencies {
      api(project.dependencies.platform(libs.koin.bom))

      api(project(":util:common"))
      api(project(":util:network"))
      api(libs.koin.core)

      implementation(project(":data:auth"))
      implementation(project(":data:auth:local"))
      implementation(project(":data:auth:remote"))
      implementation(libs.apollo.api)
      implementation(libs.apollo.engine.ktor)
      implementation(libs.apollo.normalizedCache)
      implementation(libs.apollo.normalizedCacheSqlite)
      implementation(libs.apollo.runtime)
      implementation(libs.kermit)
      implementation(libs.kotlin.stdlib)
      implementation(libs.kotlinx.serialization)
      implementation(libs.ktor.client.auth)
      implementation(libs.ktor.client.contentNegotiation)
      implementation(libs.ktor.client.logging)
      implementation(libs.ktor.serialization)
      implementation(libs.ktorfit)
    }
    iosMain.dependencies {
      implementation(libs.ktor.client.darwin)
    }
  }
}

buildkonfig {
  packageName = "io.openbeta.data.remote"

  defaultConfigs {
    val localPropertiesFile = project.rootProject.file("local.properties")
    val properties = Properties()
    properties.load(localPropertiesFile.inputStream())

    buildConfigField(
      type = STRING,
      name = "TYPE_SENSE_API_KEY",
      value = properties.getProperty("TYPE_SENSE_API_KEY"),
    )
    buildConfigField(
      type = STRING,
      name = "TYPE_SENSE_HOST",
      value = "https://typesense-01.openbeta.io/",
    )
  }
  defaultConfigs("stage") {
    buildConfigField(
      type = STRING,
      name = "API_HOST",
      value = "https://stg-api.openbeta.io/",
    )
  }
  defaultConfigs("prod") {
    buildConfigField(
      type = STRING,
      name = "API_HOST",
      value = "https://api.openbeta.io/",
    )
  }
}

apollo {
  service("open_beta") {
    packageName.set("io.openbeta.data.remote")
    addTypename.set("always")
    introspection {
      endpointUrl.set("https://api.openbeta.io/graphql")
      schemaFile.set(file("src/commonMain/graphql/schema.graphqls"))
    }
  }
}

tasks.named("runKtlintCheckOverCommonMainSourceSet") {
  dependsOn("kspCommonMainKotlinMetadata")
}

tasks.named("runKtlintFormatOverCommonMainSourceSet") {
  dependsOn("kspCommonMainKotlinMetadata")
}
