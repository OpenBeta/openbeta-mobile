import com.google.firebase.crashlytics.buildtools.gradle.CrashlyticsExtension
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
  id("io.openbeta.androidApplication")
  alias(libs.plugins.baselineprofile)
  alias(libs.plugins.compose)
  alias(libs.plugins.compose.compiler)
  alias(libs.plugins.crashlytics)
  alias(libs.plugins.googleServices)
}

android {
  namespace = "io.openbeta"

  defaultConfig {
    applicationId = "io.openbeta"
    versionCode = 10
    versionName = "2.0.0"
  }
  buildFeatures {
    compose = true
  }

  kotlin {
    compilerOptions {
      jvmTarget = JvmTarget.JVM_21
    }
  }

  buildTypes {
    release {
      isShrinkResources = true
      isMinifyEnabled = true
      isDebuggable = false
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")

      ndk {
        debugSymbolLevel = "FULL"
      }

      configure<CrashlyticsExtension> {
        nativeSymbolUploadEnabled = true
      }
    }

    debug {
      isShrinkResources = false
      isMinifyEnabled = false
      isDebuggable = true
      applicationIdSuffix = ".debug"

      ndk {
        debugSymbolLevel = "FULL"
      }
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
  implementation(libs.androidx.profileInstaller)
  implementation(libs.filekit.dialogs)
  implementation(libs.firebase.crashlytics)
  implementation(libs.firebase.crashlytics.ndk)
  implementation(libs.firebase.analytics)
  implementation(libs.kermit.crashlytics)
  implementation(libs.koin.android)
  implementation(libs.koin.core)
  implementation(libs.kotlin.stdlib)
  implementation(libs.moko.permissions)

  debugImplementation(libs.leakcanary)

  baselineProfile(project(":android:baselineprofile"))
}

afterEvaluate {
  tasks.named("assembleRelease").configure {
    finalizedBy("uploadCrashlyticsSymbolFileRelease")
  }
}
