package io.openbeta.convention

import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.jlleitschuh.gradle.ktlint.KtlintExtension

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
}

private fun Project.ktlint(action: KtlintExtension.() -> Unit) = extensions.configure<KtlintExtension>(action)
