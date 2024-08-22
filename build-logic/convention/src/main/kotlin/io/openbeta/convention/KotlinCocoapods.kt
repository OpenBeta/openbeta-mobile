package io.openbeta.convention

import org.gradle.api.Project
import org.jetbrains.kotlin.gradle.plugin.cocoapods.CocoapodsExtension

internal fun Project.configureKotlinCocoapods(
  extension: CocoapodsExtension
) = extension.apply {

  val moduleName = path.split(":")
    .drop(1)
    .joinToString("-")

  version = "1.0"
  ios.deploymentTarget = "14.1"
  name = moduleName

  framework {
    isStatic = true
    baseName = moduleName
  }
}