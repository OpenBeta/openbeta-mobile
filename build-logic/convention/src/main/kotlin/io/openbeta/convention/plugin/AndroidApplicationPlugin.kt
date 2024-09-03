package io.openbeta.convention.plugin

import com.android.build.api.dsl.ApplicationExtension
import io.openbeta.convention.configureAndroid
import io.openbeta.convention.configureDependencyAnalysis
import io.openbeta.convention.configureDetekt
import io.openbeta.convention.configureKtlint
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

class AndroidApplicationPlugin : Plugin<Project> {
  override fun apply(target: Project) = with(target) {
    with(pluginManager) {
      apply("com.android.application")
      apply("org.jetbrains.kotlin.android")
    }

    extensions.configure<ApplicationExtension> {
      buildFeatures.buildConfig = true

      configureAndroid()
      configureKtlint()
      configureDetekt()
      configureDependencyAnalysis()
    }
  }
}
