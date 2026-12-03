package io.openbeta.convention

import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

internal fun Project.configureKotlinMultiplatform() {
  kotlin {
    compilerOptions.freeCompilerArgs.add("-Xexpect-actual-classes")

    jvmToolchain(21)

    if (!pluginManager.hasPlugin("com.android.kotlin.multiplatform.library")) {
      androidTarget()
    }
    iosArm64()
    iosSimulatorArm64()

    applyDefaultHierarchyTemplate()
  }
}

private fun Project.kotlin(action: KotlinMultiplatformExtension.() -> Unit) =
  extensions.configure<KotlinMultiplatformExtension>(action)
