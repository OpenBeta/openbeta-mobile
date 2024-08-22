package io.openbeta.convention.plugin

import com.android.build.gradle.LibraryExtension
import io.openbeta.convention.libs
import io.openbeta.convention.configureKotlinAndroid
import io.openbeta.convention.configureKotlinCocoapods
import io.openbeta.convention.configureKotlinMultiplatform
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import org.jetbrains.kotlin.gradle.plugin.cocoapods.CocoapodsExtension

class KotlinMultiplatformPlugin: Plugin<Project> {

  override fun apply(target: Project):Unit = with(target){
    with(pluginManager){
      apply(libs.findPlugin("kotlinMultiplatform").get().get().pluginId)
      apply(libs.findPlugin("androidLibrary").get().get().pluginId)
    }

    extensions.configure<KotlinMultiplatformExtension>(::configureKotlinMultiplatform)
    extensions.configure<LibraryExtension>(::configureKotlinAndroid)
    extensions.configure<CocoapodsExtension>(::configureKotlinCocoapods)
  }
}