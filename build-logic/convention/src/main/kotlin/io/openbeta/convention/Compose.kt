package io.openbeta.convention

import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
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
    }
  }
  pluginManager.withPlugin("com.android.kotlin.multiplatform.library") {
    dependencies.add("androidRuntimeClasspath", libs.findLibrary("compose-uiTooling").get())
  }
}
