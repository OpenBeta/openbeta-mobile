import com.google.firebase.crashlytics.buildtools.gradle.CrashlyticsExtension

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

    // Release versions are set by CI via -PversionCode and -PversionName.
    // These defaults are only used for local debug builds.
    versionCode = findProperty("versionCode")?.toString()?.toIntOrNull() ?: 1
    versionName = findProperty("versionName")?.toString() ?: "0.0.0-dev"
  }

  signingConfigs {
    create("release") {
      val keystoreFile = System.getenv("KEYSTORE_FILE")
      if (keystoreFile != null) {
        storeFile = file(keystoreFile)
        storePassword = System.getenv("KEYSTORE_PASSWORD")
        keyAlias = System.getenv("KEY_ALIAS")
        keyPassword = System.getenv("KEY_PASSWORD")
      }
    }
  }
  buildFeatures {
    compose = true
  }

  buildTypes {
    release {
      signingConfig = signingConfigs.getByName("release")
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
  implementation(project(":data"))
  implementation(project(":deeplink"))
  implementation(project(":ui-common"))
  implementation(project(":util:common"))

  implementation(libs.androidx.activity)
  implementation(libs.androidx.activity.compose)
  implementation(libs.androidx.compose.runtime)
  implementation(libs.androidx.core)
  implementation(libs.androidx.lifecycle.common)
  implementation(libs.filekit.dialogs)
  implementation(libs.firebase.crashlytics)
  implementation(libs.firebase.crashlytics.ndk)
  implementation(libs.firebase.analytics)
  implementation(libs.kermit)
  implementation(libs.kermit.crashlytics)
  implementation(libs.koin.android)
  implementation(libs.koin.core)
  implementation(libs.kotlin.stdlib)
  implementation(libs.kotlinx.coroutines.core)
  implementation(libs.maplibre.compose)
  implementation(libs.moko.permissions)

  runtimeOnly(libs.androidx.profileInstaller)

  debugRuntimeOnly(libs.leakcanary)

  baselineProfile(project(":android:baselineprofile"))
}

afterEvaluate {
  tasks.named("assembleRelease").configure {
    finalizedBy("uploadCrashlyticsSymbolFileRelease")
  }
  tasks.named("bundleRelease").configure {
    finalizedBy("uploadCrashlyticsSymbolFileRelease")
  }
}
