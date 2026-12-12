package io.openbeta.convention.plugin

import io.openbeta.convention.configureRootDependencyAnalysis
import io.openbeta.convention.configureRootKtlint
import org.gradle.api.Plugin
import org.gradle.api.Project

/** Conventions for the root project. Apply only in the root `build.gradle.kts`. */
class RootPlugin : Plugin<Project> {
  override fun apply(target: Project) = with(target) {
    configureRootDependencyAnalysis()
    configureRootKtlint()
  }
}
