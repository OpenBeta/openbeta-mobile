package io.openbeta.convention

import io.gitlab.arturbosch.detekt.Detekt
import org.gradle.api.JavaVersion
import org.gradle.api.Project
import org.gradle.kotlin.dsl.assign
import org.gradle.kotlin.dsl.withType

internal fun Project.configureDetekt() {
  pluginManager.apply("io.gitlab.arturbosch.detekt")

  detekt {
    reports {
      html.required.set(true)
      xml.required.set(true)
      txt.required.set(true)
      sarif.required.set(true)
      md.required.set(true)
    }
    jvmTarget = JavaVersion.VERSION_17.toString()
    buildUponDefaultConfig = true
    allRules = false
    parallel = true
    config = files("$rootDir/detekt.yml")
  }
}

private fun Project.detekt(action: Detekt.() -> Unit) = tasks.withType<Detekt>().configureEach(action)
