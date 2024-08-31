package io.openbeta.convention.plugin

import com.android.build.gradle.LibraryExtension
import io.openbeta.convention.configureAndroid
import io.openbeta.convention.configureDependencyAnalysis
import io.openbeta.convention.configureDetekt
import io.openbeta.convention.configureKtlint
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

class AndroidLibraryPlugin : Plugin<Project> {
  override fun apply(target: Project) = with(target) {
    with(pluginManager) {
      apply("com.android.library")
    }

    extensions.configure<LibraryExtension> {
      configureAndroid()
      configureKtlint()
      configureDetekt()
      configureDependencyAnalysis()
    }
  }
}
