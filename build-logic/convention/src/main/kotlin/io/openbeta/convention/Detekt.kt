package io.openbeta.convention

import dev.detekt.gradle.Detekt
import dev.detekt.gradle.extensions.DetektExtension
import org.gradle.api.Project
import org.gradle.kotlin.dsl.withType

internal fun Project.configureDetekt() {
  pluginManager.apply("dev.detekt")

  extensions.configure<DetektExtension>("detekt") {
    parallel.set(true)
    allRules.set(true)
    buildUponDefaultConfig.set(true)
    config.setFrom(layout.settingsDirectory.file("detekt.yml"))
  }

  tasks.withType<Detekt>().configureEach {
    jvmTarget.set("21")

    reports {
      html.required.set(true)
      checkstyle.required.set(true)
      sarif.required.set(true)
      markdown.required.set(true)
    }
  }

  // Ensure Detekt runs after KSP when both are present.
  pluginManager.withPlugin("com.google.devtools.ksp") {
    tasks.withType<Detekt>().configureEach {
      mustRunAfter(tasks.matching { it.name.startsWith("ksp") })
    }
  }
}
