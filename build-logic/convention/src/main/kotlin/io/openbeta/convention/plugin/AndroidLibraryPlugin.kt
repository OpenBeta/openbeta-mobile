package io.openbeta.convention.plugin

import io.openbeta.convention.configureDependencyAnalysis
import io.openbeta.convention.configureDetekt
import io.openbeta.convention.configureKtlint
import io.openbeta.convention.configureLibraryAndroid
import org.gradle.api.Plugin
import org.gradle.api.Project

class AndroidLibraryPlugin : Plugin<Project> {
  override fun apply(target: Project) = with(target) {
    with(pluginManager) {
      apply("com.android.kotlin.multiplatform.library")
      apply("com.android.lint")
    }

    configureLibraryAndroid()
    configureKtlint()
    configureDetekt()
    configureDependencyAnalysis()
  }
}
