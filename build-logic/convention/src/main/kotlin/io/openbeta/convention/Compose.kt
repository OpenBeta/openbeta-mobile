package io.openbeta.convention

import com.android.build.api.dsl.KotlinMultiplatformAndroidHostTestCompilation
import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.withType
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

internal fun Project.configureCompose() {
  pluginManager.withPlugin("com.android.lint") {
    dependencies.add("lintChecks", libs.findLibrary("compose-lint-checks").get())
  }
  pluginManager.withPlugin("com.android.application") {
    dependencies.add("lintChecks", libs.findLibrary("compose-lint-checks").get())
  }

  pluginManager.withPlugin("org.jetbrains.kotlin.multiplatform") {
    extensions.configure<KotlinMultiplatformExtension> {
      sourceSets.named("commonMain") {
        dependencies {
          implementation(libs.findLibrary("compose-preview").get())
        }
      }
      targets.withType<KotlinMultiplatformAndroidLibraryTarget>().configureEach {
        androidResources.enable = true
        compilations.withType<KotlinMultiplatformAndroidHostTestCompilation>().configureEach {
          // The Compose runtime calls android.os.Trace, which throws in host tests by default.
          isReturnDefaultValues = true
        }
      }
    }
  }
  pluginManager.withPlugin("com.android.kotlin.multiplatform.library") {
    dependencies.add("androidRuntimeClasspath", libs.findLibrary("compose-uiTooling").get())
  }
}
