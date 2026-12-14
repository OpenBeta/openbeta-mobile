package io.openbeta.convention.plugin

import io.openbeta.convention.configureDependencyAnalysis
import io.openbeta.convention.configureDetekt
import io.openbeta.convention.configureKotlinMultiplatform
import io.openbeta.convention.configureKtlint
import io.openbeta.convention.configureLibraryAndroid
import org.gradle.api.Plugin
import org.gradle.api.Project

class KmpLibraryPlugin : Plugin<Project> {
  override fun apply(target: Project) = with(target) {
    with(pluginManager) {
      apply("org.jetbrains.kotlin.multiplatform")
      apply("com.android.kotlin.multiplatform.library")
      apply("com.android.lint")
    }

    configureKotlinMultiplatform()
    configureLibraryAndroid()
    configureKtlint()
    configureDetekt()
    configureDependencyAnalysis()
  }
}
