package io.openbeta.convention.plugin

import io.openbeta.convention.configureDependencyAnalysis
import io.openbeta.convention.configureDetekt
import io.openbeta.convention.configureKtlint
import io.openbeta.convention.configureTestAndroid
import org.gradle.api.Plugin
import org.gradle.api.Project

class AndroidTestPlugin : Plugin<Project> {

  override fun apply(target: Project) = with(target) {
    with(pluginManager) {
      apply("com.android.test")
    }

    configureTestAndroid()
    configureKtlint()
    configureDetekt()
    configureDependencyAnalysis()
  }
}
