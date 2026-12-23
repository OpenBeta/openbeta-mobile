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
    compileOptions { configureJavaVersion() }
    packaging { excludeLicenseFiles() }

    action()
  }
}

internal fun Project.configureLibraryAndroid() {
  val moduleNamespace = "io.openbeta" + path.replace(':', '.').replace('-', '.')
  extensions.configure<KotlinMultiplatformExtension> {
    targets.withType<KotlinMultiplatformAndroidLibraryTarget>().configureEach {
      namespace = moduleNamespace
      withHostTest {
        // Kermit and the Compose runtime call Android framework methods, which throw in host tests by default.
        isReturnDefaultValues = true
      }
    }
  }
}

internal fun Project.configureTestAndroid() {
  extensions.configure<TestExtension> {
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
