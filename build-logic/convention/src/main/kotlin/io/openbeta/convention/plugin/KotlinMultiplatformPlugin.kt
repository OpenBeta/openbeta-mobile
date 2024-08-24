package io.openbeta.convention.plugin

import io.openbeta.convention.configureKotlinMultiplatform
import io.openbeta.convention.libs
import org.gradle.api.Plugin
import org.gradle.api.Project

class KotlinMultiplatformPlugin : Plugin<Project> {

  override fun apply(target: Project): Unit = with(target) {
    with(pluginManager) {
      apply(libs.findPlugin("kotlinMultiplatform").get().get().pluginId)
    }

    configureKotlinMultiplatform()
  }
}