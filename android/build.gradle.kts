import com.google.firebase.crashlytics.buildtools.gradle.CrashlyticsExtension

plugins {
  id("io.openbeta.androidApplication")
  alias(libs.plugins.compose)
  alias(libs.plugins.compose.compiler)
  alias(libs.plugins.crashlytics)
  alias(libs.plugins.googleServices)
}

android {
  namespace = "io.openbeta"

  defaultConfig {
    applicationId = "io.openbeta"
    versionCode = 2
    versionName = "1.0.0-alpha02"
  }
  buildFeatures {
    compose = true
  }

  buildTypes {
    release {
      isShrinkResources = true
      isMinifyEnabled = true
      isDebuggable = false
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")

      configure<CrashlyticsExtension> {
        nativeSymbolUploadEnabled = true
      }
    }

    debug {
      isShrinkResources = false
      isMinifyEnabled = false
      isDebuggable = true
      applicationIdSuffix = ".debug"
    }
  }
}

dependencies {
  implementation(platform(libs.androidx.compose.bom))
  implementation(platform(libs.firebase.bom))
  implementation(platform(libs.koin.bom))

  implementation(project(":common"))

  implementation(libs.androidx.activity)
  implementation(libs.androidx.activity.compose)
  implementation(libs.androidx.compose.runtime)
  implementation(libs.androidx.compose.preview)
  implementation(libs.firebase.crashlytics)
  implementation(libs.firebase.crashlytics.ndk)
  implementation(libs.firebase.analytics)
  implementation(libs.kermit.crashlytics)
  implementation(libs.koin.android)
  implementation(libs.koin.core)
  implementation(libs.kotlin.stdlib)
  implementation(libs.maplibre)
  implementation(libs.moko.permissions)

  debugImplementation(libs.leakcanary)
}

afterEvaluate {
  tasks.named("assembleRelease").configure {
    finalizedBy("uploadCrashlyticsSymbolFileRelease")
  }
}
