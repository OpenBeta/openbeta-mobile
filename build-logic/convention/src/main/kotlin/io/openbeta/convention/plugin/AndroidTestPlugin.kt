package io.openbeta.convention.plugin

import com.android.build.api.dsl.TestExtension
import io.openbeta.convention.configureAndroid
import io.openbeta.convention.configureDependencyAnalysis
import io.openbeta.convention.configureDetekt
import io.openbeta.convention.configureKtlint
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

class AndroidTestPlugin : Plugin<Project> {

  override fun apply(target: Project) = with(target) {
    with(pluginManager) {
      apply("com.android.test")
      apply("org.jetbrains.kotlin.android")
    }

    extensions.configure<TestExtension> {
      configureAndroid()
      configureKtlint()
      configureDetekt()
      configureDependencyAnalysis()
    }
  }
}
