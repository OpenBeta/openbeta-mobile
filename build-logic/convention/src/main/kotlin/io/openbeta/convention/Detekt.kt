package io.openbeta.convention

import io.gitlab.arturbosch.detekt.Detekt
import io.gitlab.arturbosch.detekt.extensions.DetektExtension
import org.gradle.api.JavaVersion
import org.gradle.api.Project
import org.gradle.jvm.toolchain.JavaLanguageVersion
import org.gradle.jvm.toolchain.JavaToolchainService
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.withType

internal fun Project.configureDetekt() {
  pluginManager.apply("io.gitlab.arturbosch.detekt")

  val javaToolchainService = extensions.findByType(JavaToolchainService::class.java)
  if (javaToolchainService != null) {
    val launcher = javaToolchainService.launcherFor {
      languageVersion.set(JavaLanguageVersion.of(21))
    }
    tasks.withType<Detekt>().configureEach {
      jdkHome.set(launcher.map { it.metadata.installationPath })
      doFirst {
        val currentVer = System.getProperty("java.version")
        if (currentVer != null && !currentVer.startsWith("21")) {
          System.setProperty("java.version", "21.0.0")
        }
      }
    }
  }

  detekt {
    reports {
      html.required.set(true)
      xml.required.set(true)
      txt.required.set(true)
      sarif.required.set(true)
      md.required.set(true)
    }
    jvmTarget = JavaVersion.VERSION_21.toString()

    exclude { element ->
      val path = element.file.invariantSeparatorsPath
      path.contains("/generated/") || path.contains("/build/")
    }
  }

  detektExtension {
    config.setFrom(files(rootProject.file("detekt.yml")))
    buildUponDefaultConfig = true
    allRules = true
    parallel = true
  }

  // Ensure Detekt runs after KSP when both are present. This prevents task ordering issues with parallel execution.
  pluginManager.withPlugin("com.google.devtools.ksp") {
    tasks.withType<Detekt>().configureEach {
      mustRunAfter(tasks.matching { it.name.startsWith("ksp") })
    }
  }
}

private fun Project.detekt(action: Detekt.() -> Unit) = tasks.withType<Detekt>().configureEach(action)

private fun Project.detektExtension(action: DetektExtension.() -> Unit) = extensions.configure<DetektExtension>(action)
