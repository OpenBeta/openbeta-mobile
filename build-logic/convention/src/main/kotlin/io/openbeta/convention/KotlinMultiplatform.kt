package io.openbeta.convention

import org.gradle.api.Project
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

internal fun Project.configureKotlinMultiplatform(
  extension: KotlinMultiplatformExtension
) = extension.apply {
  jvmToolchain(17)

  androidTarget()
  iosArm64()
  iosX64()
  iosSimulatorArm64()

  applyDefaultHierarchyTemplate()
}