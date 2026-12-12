package io.openbeta.convention

import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.withType
import org.jlleitschuh.gradle.ktlint.KtlintExtension
import org.jlleitschuh.gradle.ktlint.tasks.BaseKtLintCheckTask

internal fun Project.configureKtlint() {
  pluginManager.apply("org.jlleitschuh.gradle.ktlint")
  ktlint {
    filter {
      exclude { element ->
        val path = element.file.invariantSeparatorsPath
        path.contains("/generated/") || path.contains("/build/")
      }
    }
  }

  // Ensure Ktlint runs after KSP when both are present. This prevents task ordering issues with parallel execution.
  pluginManager.withPlugin("com.google.devtools.ksp") {
    tasks.withType<BaseKtLintCheckTask>().configureEach {
      mustRunAfter(tasks.matching { it.name.startsWith("ksp") })
    }
  }
}

/**
 * Root-level `ktlintCheck` / `ktlintFormat` tasks that also run on the `build-logic` included build,
 * which tasks invoked from the root would otherwise skip.
 */
internal fun Project.configureRootKtlint() {
  val buildLogic = gradle.includedBuild("build-logic")

  tasks.register("ktlintCheck") {
    group = "verification"
    description = "Runs ktlint on the build-logic included build."
    dependsOn(buildLogic.task(":convention:ktlintCheck"))
  }

  tasks.register("ktlintFormat") {
    group = "formatting"
    description = "Formats the build-logic included build with ktlint."
    dependsOn(buildLogic.task(":convention:ktlintFormat"))
  }
}

private fun Project.ktlint(action: KtlintExtension.() -> Unit) = extensions.configure<KtlintExtension>(action)
