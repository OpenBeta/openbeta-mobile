package io.openbeta.convention

import com.android.build.gradle.BaseExtension
import org.gradle.api.JavaVersion
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

internal fun Project.configureAndroid() {
  android {
    compileSdkVersion(AndroidVersion.COMPILE_SDK)

    defaultConfig {
      minSdk = AndroidVersion.MIN_SDK
      targetSdk = AndroidVersion.TARGET_SDK
    }

    compileOptions {
      sourceCompatibility = JavaVersion.VERSION_17
      targetCompatibility = JavaVersion.VERSION_17
    }

    packagingOptions {
      resources {
        excludes += "/META-INF/{AL2.0,LGPL2.1}"
      }
    }
  }
}

private fun Project.android(action: BaseExtension.() -> Unit) = extensions.configure<BaseExtension>(action)
