package io.openbeta.convention

import com.android.build.api.dsl.ApplicationExtension
import com.android.build.api.dsl.CompileOptions
import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import com.android.build.api.dsl.Packaging
import com.android.build.api.dsl.TestExtension
import org.gradle.api.JavaVersion
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.withType
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

internal fun Project.configureAppAndroid(action: ApplicationExtension.() -> Unit = {}) {
  extensions.configure<ApplicationExtension> {
    compileSdk {
      version = release(AndroidVersion.COMPILE_SDK) {
        minorApiLevel = AndroidVersion.COMPILE_SDK_MINOR
      }
    }

    defaultConfig {
      minSdk = AndroidVersion.MIN_SDK
      targetSdk = AndroidVersion.TARGET_SDK
    }

    compileOptions { configureJavaVersion() }
    packaging { excludeLicenseFiles() }

    action()
  }
}

internal fun Project.configureLibraryAndroid() {
  val moduleNamespace = "io.openbeta" + path.replace(':', '.').replace('-', '.')
  plugins.withId("org.jetbrains.kotlin.multiplatform") {
    extensions.configure<KotlinMultiplatformExtension> {
      targets.withType<KotlinMultiplatformAndroidLibraryTarget>().configureEach {
        namespace = moduleNamespace
        compileSdk {
          version = release(AndroidVersion.COMPILE_SDK) {
            minorApiLevel = AndroidVersion.COMPILE_SDK_MINOR
          }
        }
        minSdk = AndroidVersion.MIN_SDK
        androidResources {
          enable = true
        }
      }
    }
  }
}

internal fun Project.configureTestAndroid() {
  extensions.configure<TestExtension> {
    compileSdk {
      version = release(AndroidVersion.COMPILE_SDK) {
        minorApiLevel = AndroidVersion.COMPILE_SDK_MINOR
      }
    }

    defaultConfig {
      minSdk = AndroidVersion.MIN_SDK
      targetSdk = AndroidVersion.TARGET_SDK
    }

    compileOptions { configureJavaVersion() }
    packaging { excludeLicenseFiles() }
  }
}

private fun CompileOptions.configureJavaVersion() {
  sourceCompatibility = JavaVersion.VERSION_21
  targetCompatibility = JavaVersion.VERSION_21
}

private fun Packaging.excludeLicenseFiles() {
  resources {
    excludes.add("/META-INF/AL2.0")
    excludes.add("/META-INF/LGPL2.1")
  }
}
