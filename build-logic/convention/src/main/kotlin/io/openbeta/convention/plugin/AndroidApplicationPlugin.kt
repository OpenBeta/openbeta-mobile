package io.openbeta.convention.plugin

import io.openbeta.convention.configureAppAndroid
import io.openbeta.convention.configureDependencyAnalysis
import io.openbeta.convention.configureDetekt
import io.openbeta.convention.configureKtlint
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.KotlinAndroidProjectExtension
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

class AndroidApplicationPlugin : Plugin<Project> {
  override fun apply(target: Project) = with(target) {
    with(pluginManager) {
      apply("com.android.application")
    }

    configureAppAndroid {
      buildFeatures.buildConfig = true
    }

    extensions.configure<KotlinAndroidProjectExtension> {
      compilerOptions {
        jvmTarget.set(JvmTarget.JVM_21)
      }
    }

    configureKtlint()
    configureDetekt()
    configureDependencyAnalysis()
  }
}
